# Phase 0 — Setup C# từng bước

Mục tiêu: máy build và chạy được BillCycle bằng `dotnet`.

Làm xong Phase 0 khi:

- [x] `dotnet --version` hiện 10.x
- [x] `dotnet run` chạy được app
- [ ] Bạn tự chạy lại được **không nhìn hướng dẫn**
- [ ] Viết vài dòng vào `docs/diff-journal.md`

---

## Bước 1 — Hiểu mình đang cài cái gì

C# **không chạy file `.cs` trực tiếp**.

```text
Program.cs  --dotnet-->  BillCycle.dll  --runtime-->  chạy
```

| Cần | Việc |
|-----|------|
| **.NET SDK** | `dotnet build` / `dotnet run` |
| `.csproj` | bản khai project, tương đương `pom.xml` bên Java |

Runtime chỉ chạy app đã build sẵn. Học lập trình thì cài **SDK**.

---

## Bước 2 — Kiểm tra máy

```bash
dotnet --version
dotnet --list-sdks
```

`dotnet --version` trả về **SDK**, không phải runtime. Máy học dùng .NET 10 LTS.

---

## Bước 3 — Cài .NET 10 SDK

Cài user-local:

```text
~/.dotnet
```

```bash
dotnet --version        # 10.0.405
```

---

## Bước 4 — PATH

Đã thêm vào `~/.zshrc`:

```bash
export DOTNET_ROOT="$HOME/.dotnet"
export PATH="$DOTNET_ROOT:$PATH"
```

Terminal đang mở sẵn không tự nhận. Mở tab mới, hoặc `source ~/.zshrc`.

---

## Bước 5 — Project C#

```bash
cd ~/Documents/twinstack-lab/csharp
```

Có sẵn:

- `BillCycle.csproj`
- `Program.cs` — entry point

C# hiện đại cho **top-level statements**:

```csharp
Console.WriteLine("BillCycle ready");
```

Compiler tự bọc thành `Program.Main`.

Chạy:

```bash
dotnet run
```

Build riêng:

```bash
dotnet build
# output: bin/Debug/net10.0/BillCycle.dll
```

---

## Bước 6 — Tự kiểm tra

Đóng terminal, mở terminal mới:

```bash
dotnet --version
cd ~/Documents/twinstack-lab/csharp && dotnet run
```

Phase 0 xong khi lệnh trên chạy được. Phase 1: [`phase-1.md`](phase-1.md).
