# Phase 0 — Setup Java từng bước

Mục tiêu: máy compile và chạy được PantryKeep bằng Maven.

Làm xong Phase 0 khi:

- [x] `java -version` hiện Temurin 21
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

## Bước 3 — JDK 21 (Temurin)

Máy học dùng **Eclipse Temurin 21 LTS**, cài user-local:

```text
~/.local/opt/jdk-21/Contents/Home     ← JAVA_HOME
```

```bash
echo $JAVA_HOME
java -version
# openjdk version "21.0.13.1" ... Temurin-21.0.13.1+2
javac -version
```

---

## Bước 4 — Maven

Maven đọc `pom.xml` rồi tải thư viện, gọi `javac`, chạy app / test.

```text
~/.local/opt/maven
```

```bash
mvn -version
# Apache Maven 3.10.3
# Java version: 21.0.13.1 ... Eclipse Adoptium
```

Nếu `mvn -version` hiện Java khác 21, `JAVA_HOME` đang sai.

---

## Bước 5 — PATH

Đã thêm vào `~/.zshrc`:

```bash
export JAVA_HOME="$HOME/.local/opt/jdk-21/Contents/Home"
export PATH="$JAVA_HOME/bin:$HOME/.local/opt/maven/bin:$PATH"
```

Terminal đang mở sẵn không tự nhận. Mở tab mới, hoặc `source ~/.zshrc`.

---

## Bước 6 — Layout project

```text
src/main/java/com/twinstack/pantrykeep/App.java
```

`package com.twinstack.pantrykeep;` ↔ thư mục `com/twinstack/pantrykeep/`.

`pom.xml`:

- `groupId` + `artifactId` ≈ tên project
- `maven.compiler.release` = 21
- `exec-maven-plugin` → chạy `main` bằng `mvn exec:java`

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

App Phase 3 còn nhiều file và cần `sqlite-jdbc` trên classpath, nên chạy hằng ngày dùng Maven, không `javac` một file.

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
