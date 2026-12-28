# CI/CD — TwinStack Lab

Repo: [D-nice69/twinstack](https://github.com/D-nice69/twinstack)

## Trạng thái

| Phần | Trạng thái | Ghi chú |
|------|-----------|---------|
| CI Java (PantryKeep) | **Đang chạy** | `mvn verify` (test + build jar) trên Java 25 mỗi lần push `main` / mở PR có đổi `java/` |
| CI C# (BillCycle) | Chưa có | Thêm khi C# có unit test (Phase 4 C#) |
| CD (deploy lên AWS) | Chưa có | Web Spring Boot đã có (Phase 5); còn thiếu hạ tầng AWS — xem [`aws-infra.md`](aws-infra.md) |
| Terraform trong pipeline | Chưa có | Bước B trong [`aws-infra.md`](aws-infra.md) |

**CI** (Continuous Integration): mỗi lần đẩy code, máy GitHub tự build và chạy test.  
**CD** (Continuous Delivery/Deployment): test qua thì tự đưa bản mới lên server.  
**Terraform** không phải CI/CD. Terraform mô tả hạ tầng AWS bằng code; pipeline CI/CD *gọi* Terraform.

---

## 1. Luồng CI hiện tại

```mermaid
flowchart LR
    Push["git push / mở PR"] --> Filter{"Có đổi java/ hoặc workflow?"}
    Filter -- "không" --> Skip["Không chạy"]
    Filter -- "có" --> Runner["Máy ubuntu-latest của GitHub"]
    Runner --> Checkout["checkout code"]
    Checkout --> Jdk["cài Temurin 25 + cache Maven"]
    Jdk --> Test["mvn -B -ntp verify trong java/"]
    Test -- "pass" --> Green["Badge xanh"]
    Test -- "fail" --> Red["Badge đỏ + upload surefire-reports"]
```

File: [`.github/workflows/java-ci.yml`](../.github/workflows/java-ci.yml)

### Khi nào chạy

| Sự kiện | Điều kiện |
|---------|-----------|
| `push` | nhánh `main`, có file đổi trong `java/**` hoặc chính file workflow |
| `pull_request` | PR có file đổi trong `java/**` hoặc file workflow |
| `workflow_dispatch` | bấm **Run workflow** trong tab Actions |

Sửa `csharp/`, `docs/`, `README.md` gốc **không** kích hoạt CI Java.

### Từng phần của workflow

| Khối | Ý nghĩa |
|------|---------|
| `permissions: contents: read` | Job chỉ được đọc code, không ghi repo |
| `concurrency` + `cancel-in-progress` | Push liên tục trên cùng nhánh: hủy lần chạy cũ, chỉ giữ lần mới nhất |
| `runs-on: ubuntu-latest` | Máy Linux tạm của GitHub, xóa sau khi chạy |
| `timeout-minutes: 15` | Treo quá 15 phút thì dừng |
| `working-directory: java` | Mọi lệnh `run` chạy trong `java/` |
| `actions/checkout` | Tải code commit đang test |
| `actions/setup-java` | Cài JDK Temurin 25 (giống máy học), cache `~/.m2` theo `java/pom.xml` |
| `mvn -B -ntp verify` | Chạy 58 test rồi đóng gói jar Spring Boot (bắt lỗi đóng gói sớm, trước khi có deploy). `-B` không hỏi tương tác; `-ntp` không in tiến trình tải file |
| `upload-artifact` (khi fail) | Lưu `java/target/surefire-reports/` 7 ngày |

### Vì sao action ghim bằng commit SHA

```yaml
- uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
```

Tag `v7` có thể bị chủ action trỏ sang commit khác. Commit SHA không đổi được. Comment `# v7.0.1` để người đọc biết bản nào.

Nâng version: lấy SHA của tag mới rồi thay cả SHA lẫn comment.

```bash
git ls-remote --tags https://github.com/actions/checkout | grep 'refs/tags/v7'
```

---

## 2. Xem kết quả

- Badge trong [`README.md`](../README.md): xanh = pass, đỏ = fail.
- Tab **Actions**: [github.com/D-nice69/twinstack/actions](https://github.com/D-nice69/twinstack/actions)
- Mở một lần chạy → job **mvn verify (PantryKeep)** → bước **Test + build jar** để xem log Maven.

Log pass có:

```text
Tests run: 58, Failures: 0, Errors: 0, Skipped: 0
...
Building jar: .../pantry-keep-0.5.0-SNAPSHOT.jar
BUILD SUCCESS
```

---

## 3. Khi CI đỏ

1. Mở lần chạy đỏ, bước **Test + build jar**, tìm dòng `[ERROR]` có tên test và `expected: <...> but was: <...>`.
2. Muốn đọc báo cáo đầy đủ: cuối trang lần chạy, mục **Artifacts** → tải `surefire-reports`.
3. Chạy lại đúng lệnh CI trên máy:

```bash
cd ~/Documents/twinstack-lab/java
mvn -B -ntp verify
```

4. Sửa, chạy lại đến khi xanh, rồi `git push`.

Máy pass mà CI đỏ: thường do test phụ thuộc file/ngày giờ trên máy. Test PantryKeep đã dùng `@TempDir` và ngày tương đối nên không gặp lỗi này.

---

## 4. Quy trình hằng ngày

```bash
cd ~/Documents/twinstack-lab
mvn -f java/pom.xml -q test        # chạy test trước khi đẩy
git add .
git commit -m "mô tả ngắn"
git push
```

Sau đó xem tab Actions.

Muốn review trước khi vào `main`:

```bash
git switch -c feature/ten-viec
git push -u origin feature/ten-viec
```

Mở Pull Request trên GitHub. CI chạy trên PR; xanh thì merge.

---

## 5. Kế hoạch CI/CD tiếp theo

Chưa làm. Thứ tự dự kiến, khớp [`aws-infra.md`](aws-infra.md):

| Workflow | Việc | Khi nào |
|----------|------|---------|
| `infra.yml` | `terraform fmt -check`, `validate`, `plan` trên PR; `apply` khi merge `main`, cần duyệt tay qua GitHub Environment | Bước B |
| `deploy.yml` | Build jar → upload S3 → ra lệnh EC2 qua SSM tải jar mới, restart → gọi `/actuator/health` kiểm tra | Bước D, sau Phase 5 |
| `csharp-ci.yml` | `dotnet test` cho `csharp/**` | Khi C# có test |

Kết nối GitHub → AWS dùng **OIDC**: GitHub xin quyền tạm thời cho từng lần chạy. **Không** lưu access key AWS trong GitHub Secrets.
