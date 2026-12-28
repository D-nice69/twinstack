# Phase 0 — Setup Java từng bước

Mục tiêu: máy compile và chạy được PantryKeep bằng Maven.

Làm xong Phase 0 khi:

- [x] `java -version` hiện Temurin 25 (Phase 0–4 dùng 21, Phase 5 lên 25)
- [x] `mvn -version` chạy được
- [x] `mvn -q compile exec:java` mở được app
- [ ] Bạn tự chạy lại được **không nhìn hướng dẫn**
- [ ] Viết vài dòng vào `docs/diff-journal.md`

Lệnh chạy hằng ngày: [`run.md`](run.md)

---

## Bước 1 — Hiểu mình đang cài cái gì

Java **không chạy file `.java` trực tiếp**.

```text
App.java  --javac-->  App.class (bytecode)  --JVM-->  chạy
```

| Cần | Việc |
|-----|------|
| **JDK** | biên dịch (`javac`) và chạy (`java`) |
| **Maven** | đọc `pom.xml`, gọi `javac`, chạy `main` |

Chỉ cài JRE thì chạy được app người khác, **không compile** được. Học lập trình thì cài JDK.

---

## Bước 2 — Kiểm tra máy

```bash
java -version
javac -version
mvn -version
```

Ghi nhớ: `java` chạy; `javac` biên dịch. JDK có cả hai.

---

## Bước 3 — JDK 25 (Temurin)

Máy học dùng **Eclipse Temurin 25 LTS** (LTS mới nhất), cài user-local. JDK 21 vẫn giữ cạnh đó:

```text
~/.local/opt/jdk-25 -> jdk-25.0.5.1+2   ← JAVA_HOME = jdk-25/Contents/Home
~/.local/opt/jdk-21 -> jdk-21.0.13.1+2  (Phase 0–4, giữ để so sánh)
```

```bash
echo $JAVA_HOME
java -version
# openjdk version "25.0.5.1" 2026-11-17 LTS ... Temurin-25.0.5.1+2
javac -version
```

Cài lại JDK 25 trên máy Apple Silicon (bản `aarch64`; máy Intel đổi thành `x64`):

```bash
cd /tmp
base="https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2"
f="OpenJDK25U-jdk_aarch64_mac_hotspot_25.0.5.1_2.tar.gz"
curl -fLO "$base/$f" && curl -fLO "$base/$f.sha256.txt"
shasum -a 256 -c "$f.sha256.txt"          # phải in: OK
tar -xzf "$f" -C ~/.local/opt
ln -sfn jdk-25.0.5.1+2 ~/.local/opt/jdk-25
```

Vì sao lên 25: Java 21 vẫn còn hỗ trợ, nhưng 25 là LTS mới nhất, Spring Boot 4.2 chạy tốt trên đó, và SRS chọn Java 25.

---

## Bước 4 — Maven

Maven đọc `pom.xml` rồi tải thư viện, gọi `javac`, chạy app / test.

```text
~/.local/opt/maven
```

```bash
mvn -version
# Apache Maven 3.10.3
# Java version: 25.0.5.1 ... Eclipse Adoptium
```

Nếu `mvn -version` hiện Java khác 25, `JAVA_HOME` đang sai.

---

## Bước 5 — PATH

Đã thêm vào `~/.zshrc`:

```bash
export JAVA_HOME="$HOME/.local/opt/jdk-25/Contents/Home"
export PATH="$JAVA_HOME/bin:$HOME/.local/opt/maven/bin:$PATH"
```

Muốn tạm quay lại JDK 21 trong một terminal: `export JAVA_HOME="$HOME/.local/opt/jdk-21/Contents/Home"; export PATH="$JAVA_HOME/bin:$PATH"`. Từ Phase 5, project **không build được trên 21** (`pom.xml` đặt `java.version` = 25).

Terminal đang mở sẵn không tự nhận. Mở tab mới, hoặc `source ~/.zshrc`.

---

## Bước 6 — Layout project

```text
src/main/java/com/twinstack/pantrykeep/App.java
```

`package com.twinstack.pantrykeep;` ↔ thư mục `com/twinstack/pantrykeep/`.

`pom.xml`:

- `groupId` + `artifactId` ≈ tên project
- Phase 5: kế thừa `spring-boot-starter-parent`, `java.version` = 25 (parent tự đặt `maven.compiler.release`)
- `exec-maven-plugin` → chạy console `App.main` bằng `mvn exec:java`
- `spring-boot-maven-plugin` → chạy web bằng `mvn spring-boot:run`, đóng gói jar chạy được

Entry point Java nằm trong class:

```java
public class App {
    public static void main(String[] args) {
        new ConsoleApp().run();
    }
}
```

Chạy:

```bash
cd ~/Documents/twinstack-lab/java
mvn -q compile exec:java
```

Maven đọc `pom.xml` → `javac` ra `target/classes/` → JVM chạy `main` → menu PantryKeep.

Thử tay, không qua Maven:

```bash
cd ~/Documents/twinstack-lab/java
mkdir -p /tmp/pk-java
javac -d /tmp/pk-java src/main/java/com/twinstack/pantrykeep/App.java
```

App hiện có nhiều file và cần `sqlite-jdbc`, Spring Boot trên classpath, nên chạy hằng ngày dùng Maven, không `javac` một file.

---

## Bước 7 — Tự kiểm tra

Đóng terminal, mở terminal mới:

```bash
java -version
mvn -version
cd ~/Documents/twinstack-lab/java && mvn -q compile exec:java
```

Phải thấy menu PantryKeep. Gõ `0` để thoát.

Nếu `java: command not found` → PATH chưa vào shell mới. Đọc lại Bước 5.
