# Deploy PantryKeep lên production

File này là checklist deploy **app** (jar + React) lên prod đang chạy. Hạ tầng Terraform chỉ đụng khi sửa `java/infra/terraform/`.

Chỉ deploy khi người dùng yêu cầu rõ trong lượt chat đó. Không tự deploy vì “tiện kiểm tra”.

URL: [https://d1bp4t0ryh19a0.cloudfront.net](https://d1bp4t0ryh19a0.cloudfront.net)

## Hằng số

| Tên | Giá trị |
|-----|---------|
| Region | `ap-southeast-1` |
| Account | `674033097371` |
| EC2 | `i-02cede88242adca9c` |
| CloudFront | `E1A3IZ05WSXLRJ` |
| Artifact bucket | `pantrykeep-artifact-674033097371` |
| Web bucket | `pantrykeep-web-674033097371` |
| Jar local | `java/target/pantry-keep-0.5.0-SNAPSHOT.jar` |
| Jar trên S3 | `s3://pantrykeep-artifact-674033097371/releases/pantry-keep.jar` |
| DB prod | `/opt/pantrykeep/data/pantry.db` — không xóa, không ghi đè |
| Spring prod | `--server.address=0.0.0.0 --pantrykeep.cors.allowed-origin=https://d1bp4t0ryh19a0.cloudfront.net` |

CloudFront: `/` lấy file từ web bucket; `/api/*`, `/actuator/*`, `/oauth2/*`, `/login/*` đi EC2 cổng 8080. React production phải nằm trên **cả** artifact `releases/web/` **và** web bucket.

## Làm đúng thứ tự này

1. Hỏi/chờ người dùng yêu cầu deploy (đã có thì bỏ qua).
2. `aws sts get-caller-identity`. Hết phiên thì `aws login`.
3. EC2 phải `running`. Nếu `stopped` (lịch tắt 23:00): `aws ec2 start-instances`, chờ `running`.
4. Test + đóng gói jar. Build React với `VITE_API_BASE=` trống.
5. Upload jar, sync web hai bucket, **copy đè** `index.html`.
6. SSM `/usr/local/bin/pantrykeep-deploy`.
7. Invalidate CloudFront `/*`.
8. Kiểm tra health, `index.html` trỏ asset mới, login.

Không `terraform apply` trong lần deploy app. Không sửa systemd, CORS, bind, security group nếu app đã chạy HTTPS. Không upload `data/pantry.db`. Không tắt Vite local cổng 5173.

`aws s3 sync` có thể bỏ qua `index.html` khi kích thước không đổi. Luôn `aws s3 cp` lại file này sau sync.

## Lệnh một lần

Chạy từ máy học, repo `~/Documents/twinstack-lab`.

```bash
set -euo pipefail
source ~/.zshrc 2>/dev/null || true
export JAVA_HOME="${JAVA_HOME:-$HOME/.local/opt/jdk-25/Contents/Home}"
export PATH="$JAVA_HOME/bin:$HOME/.local/opt/apache-maven-3.10.3/bin:$PATH"

REGION=ap-southeast-1
INSTANCE=i-02cede88242adca9c
DIST=E1A3IZ05WSXLRJ
ARTIFACT=pantrykeep-artifact-674033097371
WEB=pantrykeep-web-674033097371
ROOT="$HOME/Documents/twinstack-lab/java"
APP="https://d1bp4t0ryh19a0.cloudfront.net"

aws sts get-caller-identity --output json
STATE=$(aws ec2 describe-instances --region "$REGION" --instance-ids "$INSTANCE" \
  --query 'Reservations[0].Instances[0].State.Name' --output text)
if [ "$STATE" = stopped ]; then
  aws ec2 start-instances --region "$REGION" --instance-ids "$INSTANCE"
  aws ec2 wait instance-running --region "$REGION" --instance-ids "$INSTANCE"
fi
STATE=$(aws ec2 describe-instances --region "$REGION" --instance-ids "$INSTANCE" \
  --query 'Reservations[0].Instances[0].State.Name' --output text)
test "$STATE" = running

cd "$ROOT"
mvn -q test
mvn -q -DskipTests package
cd "$ROOT/web"
VITE_API_BASE= pnpm build
# dist JS không được chứa localhost:8080
! grep -q 'localhost:8080' dist/assets/*.js

aws s3 cp "$ROOT/target/pantry-keep-0.5.0-SNAPSHOT.jar" \
  "s3://$ARTIFACT/releases/pantry-keep.jar" --region "$REGION"
aws s3 sync "$ROOT/web/dist/" "s3://$ARTIFACT/releases/web/" --delete --region "$REGION"
aws s3 sync "$ROOT/web/dist/" "s3://$WEB/" --delete --region "$REGION"
aws s3 cp "$ROOT/web/dist/index.html" "s3://$ARTIFACT/releases/web/index.html" \
  --region "$REGION" --cache-control 'no-cache, no-store, must-revalidate' \
  --content-type 'text/html; charset=utf-8'
aws s3 cp "$ROOT/web/dist/index.html" "s3://$WEB/index.html" \
  --region "$REGION" --cache-control 'no-cache, no-store, must-revalidate' \
  --content-type 'text/html; charset=utf-8'

CMD=$(aws ssm send-command --region "$REGION" --instance-ids "$INSTANCE" \
  --document-name AWS-RunShellScript --comment 'deploy pantrykeep' \
  --parameters 'commands=["/usr/local/bin/pantrykeep-deploy"]' \
  --timeout-seconds 300 --query 'Command.CommandId' --output text)
for i in $(seq 1 60); do
  STATUS=$(aws ssm get-command-invocation --region "$REGION" --command-id "$CMD" \
    --instance-id "$INSTANCE" --query Status --output text 2>/dev/null || echo Pending)
  echo "ssm=$STATUS"
  case "$STATUS" in
    Success) break ;;
    Failed|Cancelled|TimedOut)
      aws ssm get-command-invocation --region "$REGION" --command-id "$CMD" \
        --instance-id "$INSTANCE" --output json
      exit 1
      ;;
  esac
  sleep 3
done

INV=$(aws cloudfront create-invalidation --distribution-id "$DIST" --paths '/*' \
  --query 'Invalidation.Id' --output text)
echo "invalidation=$INV"
for i in $(seq 1 30); do
  INV_STATUS=$(aws cloudfront get-invalidation --distribution-id "$DIST" --id "$INV" \
    --query 'Invalidation.Status' --output text)
  echo "inv=$INV_STATUS"
  [ "$INV_STATUS" = Completed ] && break
  sleep 4
done

for i in $(seq 1 20); do
  if curl -fsS --max-time 8 "$APP/actuator/health"; then
    echo
    break
  fi
  echo "health-wait-$i"
  sleep 3
done
curl -fsS --max-time 10 "$APP/" | grep -o 'index-[^"]*'
```

Kỳ vọng health: `{"groups":["liveness","readiness"],"status":"UP"}`. `index.html` phải trỏ file hash vừa build trong `java/web/dist/index.html`.

## Kiểm tra tối thiểu sau deploy

```bash
curl -fsS https://d1bp4t0ryh19a0.cloudfront.net/actuator/health
curl -sS -D - -o /dev/null -H 'Origin: https://d1bp4t0ryh19a0.cloudfront.net' \
  -H 'Accept: application/json' \
  https://d1bp4t0ryh19a0.cloudfront.net/api/v1/auth/csrf
```

CSRF GET phải `200`, `access-control-allow-origin` là URL CloudFront.

Mở trình duyệt, đăng nhập `admin@local` / `Admin@local1`. Nếu lượt này đổi UI thì bấm đúng màn vừa sửa. Không cần soi bytecode trên EC2, không cần tạo lại CloudFront.

Giữ nguyên DB: SSM chỉ cần khi nghi app không lên:

```bash
aws ssm send-command --region ap-southeast-1 --instance-ids i-02cede88242adca9c \
  --document-name AWS-RunShellScript \
  --parameters 'commands=["ls -l /opt/pantrykeep/data/pantry.db","systemctl is-active pantrykeep","systemctl show pantrykeep -p ExecStart --no-pager"]'
```

`ExecStart` phải còn `0.0.0.0`, CORS CloudFront, `--pantrykeep.db-path=/opt/pantrykeep/data/pantry.db`.

## Khi nào mới đụng Terraform

Sửa CloudFront, security group, lịch tắt EC2, bucket: `java/infra/terraform/envs/prod`. Xem [`../infra/terraform/README.md`](../infra/terraform/README.md). Deploy app hằng ngày không chạy `plan`/`apply`.

Bật lại máy sau 23:00:

```bash
aws ec2 start-instances --region ap-southeast-1 --instance-ids i-02cede88242adca9c
```
