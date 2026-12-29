# Phase 1 — BillCycle trên console

Phase 0 bạn chạy `dotnet run` và thấy một dòng chữ.  
Phase 1 vẫn `dotnet run`, nhưng app hỏi việc rồi in danh sách hóa đơn. Chưa mở trình duyệt.

File này ghi **cú pháp C#** để bạn học. Đọc ví dụ, hiểu từng dòng, rồi **tự gõ** vào file của bạn. Đừng copy nguyên cả app một lần.

Làm xong Phase 1 khi checklist cuối file đều tick.

Quy tắc nghiệp vụ: [`vi/srs/billcycle-v0.1/features/f-02-quan-ly-hoa-don.md`](vi/srs/billcycle-v0.1/features/f-02-quan-ly-hoa-don.md)

---

## Bạn sẽ học gì

| Concept | Việc dùng trong BillCycle |
|---------|---------------------------|
| `class` | `Bill` giữ tên, tiền, chu kỳ, ngày đến hạn |
| `enum` | danh sách giá trị cố định: chu kỳ, nhóm, trạng thái |
| `List<T>` | danh sách hóa đơn trong bộ nhớ |
| `decimal` | tiền VND, không dùng `double` |
| `DateOnly` | ngày đến hạn, không cần giờ |
| Validation | amount `0` thì báo lỗi, không crash |
| `while` + `Console.ReadLine` | menu console |

---

## Cấu trúc thư mục khi xong Phase 1

```text
csharp/
├── BillCycle.csproj
├── Program.cs                 # menu console
└── Domain/
    ├── BillingCycle.cs        # enum chu kỳ
    ├── BillCategory.cs        # enum nhóm
    ├── BillStatus.cs          # enum trạng thái
    ├── Bill.cs                # class hóa đơn
    ├── DueDateCalculator.cs   # tính NextDueDate
    └── BillBook.cs            # List<Bill> + thêm/list/lọc
```

Tạo thư mục:

```bash
cd ~/Documents/twinstack-lab/csharp
mkdir -p Domain
```

Mỗi file `.cs` trong project được `dotnet build` biên dịch cùng nhau. Không cần khai báo file trong `.csproj`.

---

## Cú pháp nền — đọc trước khi làm bước

### Namespace

Namespace nhóm code, giống `package` bên Java.

```csharp
namespace BillCycle.Domain;
```

Dấu `;` cuối dòng = file-scoped namespace: cả file thuộc namespace đó.

File khác muốn dùng class này thì:

```csharp
using BillCycle.Domain;
```

`Program.cs` Phase 1 sẽ có dòng `using` này ở đầu file.

### `public` và tên file

```csharp
public enum BillingCycle { Weekly, Monthly, Yearly }
```

- `public`: file khác dùng được
- Tên file nên trùng tên kiểu: `BillingCycle.cs`

### Biến và kiểu

```csharp
string name = "Internet VNPT";
int dueDay = 15;
decimal amount = 250000m;   // hậu tố m = decimal
bool ok = true;
```

`var` bảo compiler tự đoán kiểu:

```csharp
var bills = new List<Bill>();  // giống List<Bill> bills = new List<Bill>();
```

Phase 1 nên viết kiểu rõ khi đang học; `var` dùng khi kiểu đã hiển nhiên.

---

## Bước 1 — Kiểm tra project

Project đã tên BillCycle. Giữ nội dung `BillCycle.csproj` như sau:

```xml
<Project Sdk="Microsoft.NET.Sdk">

  <PropertyGroup>
    <OutputType>Exe</OutputType>
    <TargetFramework>net10.0</TargetFramework>
    <ImplicitUsings>enable</ImplicitUsings>
    <Nullable>enable</Nullable>
  </PropertyGroup>

</Project>
```

Ý nghĩa:

| Dòng | Nghĩa |
|------|--------|
| `OutputType>Exe` | chạy được bằng `dotnet run` |
| `net10.0` | dùng .NET 10 |
| `ImplicitUsings` | tự có `using System;` nên `Console` dùng được ngay |
| `Nullable` | bật cảnh báo `string` có thể null |

`Program.cs` hiện tại:

```csharp
Console.WriteLine("BillCycle ready");
```

Chạy:

```bash
cd ~/Documents/twinstack-lab/csharp
dotnet run
```

Phải thấy `BillCycle ready`. `bin/` và `obj/` tự sinh lại; không sửa tay.

---

## Bước 2 — Tạo enum

**Enum** = kiểu chỉ nhận một giá trị trong danh sách bạn đặt tên.

Vì sao không dùng `string`: `"monthly"`, `"MONTHLY"`, `"thang"` dễ lệch. Enum bắt compiler kiểm tra.

### Cú pháp

```csharp
namespace BillCycle.Domain;

public enum BillingCycle
{
    Weekly,
    Monthly,
    Yearly
}
```

Từng phần:

| Chữ | Nghĩa |
|-----|--------|
| `public` | chỗ khác dùng được |
| `enum` | khai báo danh sách cố định |
| `BillingCycle` | tên kiểu; không đặt `BillCycle` vì trùng tên project |
| `Weekly, Monthly, Yearly` | các giá trị hợp lệ |
| dấu `,` | ngăn cách; giá trị cuối không bắt buộc có `,` |

Dùng:

```csharp
BillingCycle cycle = BillingCycle.Monthly;
Console.WriteLine(cycle);   // in: Monthly
```

Gán sai thì **không compile**:

```csharp
// BillingCycle cycle = "Monthly";  // lỗi: string khác enum
// BillingCycle cycle = BillingCycle.Daily;  // lỗi: không có Daily
```

Bên dưới máy lưu số: `Weekly = 0`, `Monthly = 1`, `Yearly = 2`. Khi học cứ viết tên, không cần dùng số.

### Việc bạn làm

Tạo 3 file, tự gõ:

**`Domain/BillingCycle.cs`**

```csharp
namespace BillCycle.Domain;

public enum BillingCycle
{
    Weekly,
    Monthly,
    Yearly
}
```

**`Domain/BillCategory.cs`**

```csharp
namespace BillCycle.Domain;

public enum BillCategory
{
    NhaO,
    TienIch,
    GiaiTri,
    Khac
}
```

**`Domain/BillStatus.cs`**

```csharp
namespace BillCycle.Domain;

public enum BillStatus
{
    Active,
    Paused,
    Cancelled
}
```

Phase 1 hóa đơn mới luôn `BillStatus.Active`. `Paused` / `Cancelled` để Phase 3.

Kiểm tra compile:

```bash
dotnet build
```

Nếu lỗi, đọc dòng `error CS...` — thường sai tên file, thiếu `;`, hoặc thiếu `}`.

---

## Bước 3 — Class `Bill` + validation

**Class** = khuôn tạo object. Một `Bill` là một hóa đơn cụ thể.

### Property — chỗ giữ dữ liệu

```csharp
public string Name { get; set; }
```

| Phần | Nghĩa |
|------|--------|
| `public` | bên ngoài đọc/ghi được |
| `string` | kiểu chữ |
| `Name` | tên property, viết hoa chữ cái đầu (PascalCase) |
| `{ get; set; }` | `get` = đọc, `set` = gán |

Gán và đọc:

```csharp
bill.Name = "Netflix";
Console.WriteLine(bill.Name);
```

Phase 1 có thể để `{ get; set; }` cho dễ. Sau này siết `set` nếu muốn.

### Constructor — chạy khi `new`

```csharp
public Bill(string name, decimal amount)
{
    Name = name;
    Amount = amount;
}
```

Tạo object:

```csharp
var bill = new Bill("Netflix", 260000m);
```

### `if` và `throw`

```csharp
if (amount <= 0)
{
    throw new ArgumentException("Số tiền phải là số nguyên VND lớn hơn 0.");
}
```

- `if (điều kiện)` — nếu đúng thì chạy khối `{ }`
- `throw` — dừng việc tạo `Bill`, báo lỗi
- `ArgumentException` — loại lỗi “tham số không hợp lệ”

Số nguyên VND: không nhận `250000.5`. Cú pháp kiểm tra phần lẻ:

```csharp
if (amount != decimal.Truncate(amount))
{
    throw new ArgumentException("Số tiền phải là số nguyên VND lớn hơn 0.");
}
```

`decimal.Truncate(250000.5m)` ra `250000` — khác số gốc nên bị từ chối.

Chuỗi rỗng:

```csharp
if (string.IsNullOrWhiteSpace(name))
{
    throw new ArgumentException("Tên hóa đơn không được để trống.");
}

name = name.Trim();   // bỏ khoảng trắng hai đầu
```

`dueDay` theo chu kỳ:

```csharp
if (cycle == BillingCycle.Monthly || cycle == BillingCycle.Yearly)
{
    if (dueDay < 1 || dueDay > 28)
    {
        throw new ArgumentException("Ngày đến hạn tháng phải từ 1 đến 28.");
    }
}
```

- `||` = hoặc
- `&&` = và
- `==` so sánh bằng; `=` là gán

### Khung `Domain/Bill.cs` để bạn điền

Tự gõ file này. Chỗ `// TODO` bạn viết validation như các ví dụ trên.

```csharp
namespace BillCycle.Domain;

public class Bill
{
    public string Name { get; set; }
    public BillCategory Category { get; set; }
    public decimal Amount { get; set; }
    public BillingCycle Cycle { get; set; }
    public int DueDay { get; set; }
    public DateOnly NextDueDate { get; set; }
    public BillStatus Status { get; set; }

    public Bill(
        string name,
        BillCategory category,
        decimal amount,
        BillingCycle cycle,
        int dueDay,
        DateOnly today)
    {
        // TODO: Trim + kiểm tra name
        // TODO: kiểm tra amount > 0 và là số nguyên
        // TODO: kiểm tra dueDay theo cycle
        // TODO: gán property
        // TODO: Status = BillStatus.Active
        // TODO: NextDueDate = DueDateCalculator.NextDueDate(cycle, dueDay, today)
        //       (Bước 4 mới viết calculator; tạm thời có thể gán today)
    }
}
```

`DateOnly` = ngày không có giờ. Tạo ngày:

```csharp
var day = new DateOnly(2026, 12, 19);           // 19/12/2026
var today = DateOnly.FromDateTime(DateTime.Today);
```

**Vì sao `decimal`:** `double` là số thực nhị phân, `0.1 + 0.2` có thể lệch. Tiền dùng `decimal`. Literal phải có `m`: `250000m`. `250000.0` không có `m` là `double`.

### Bài tập nhỏ — tạm sửa `Program.cs` để thử

```csharp
using BillCycle.Domain;

var today = DateOnly.FromDateTime(DateTime.Today);

var bill = new Bill(
    "Internet VNPT",
    BillCategory.TienIch,
    250000m,
    BillingCycle.Monthly,
    15,
    today);

Console.WriteLine($"{bill.Name} | {bill.Amount} | {bill.NextDueDate}");
```

`$"..."` = nội suy chuỗi: `{bill.Name}` được thay bằng giá trị.

Thử tiếp, mỗi lần chạy lại:

1. amount `0m` → phải thấy lỗi, không in hóa đơn
2. amount `250000.5m` → bị từ chối
3. dueDay `31` với `Monthly` → bị từ chối

Nếu chương trình **crash** với chữ đỏ, validation chưa bắt được — đó là việc cần sửa. Phase 1 menu sẽ `try/catch` để app không tắt; Bước 6.

---

## Bước 4 — Tính `NextDueDate`

Tách hàm ra class riêng để `Bill` không ôm hết logic ngày.

### Cú pháp method static

```csharp
public static DateOnly NextDueDate(BillingCycle cycle, int dueDay, DateOnly today)
{
    // return một DateOnly
}
```

| Phần | Nghĩa |
|------|--------|
| `static` | gọi bằng tên class, không cần `new` |
| `DateOnly` | kiểu trả về |
| `NextDueDate(...)` | tên method + tham số |

Gọi:

```csharp
var next = DueDateCalculator.NextDueDate(BillingCycle.Monthly, 15, today);
```

### `switch` chọn chu kỳ

```csharp
switch (cycle)
{
    case BillingCycle.Monthly:
        return NextMonthly(dueDay, today);
    case BillingCycle.Weekly:
        return NextWeekly(dueDay, today);
    case BillingCycle.Yearly:
        return NextYearly(dueDay, today);
    default:
        throw new ArgumentOutOfRangeException(nameof(cycle));
}
```

### MONTHLY — quy tắc

Hôm nay **19/12/2026**:

| DueDay | NextDueDate | Lý do |
|--------|-------------|--------|
| 15 | 15/01/2027 | Ngày 15 tháng này đã qua |
| 19 | 19/12/2026 | Đúng hôm nay vẫn tính kỳ này chưa trả |
| 20 | 20/12/2026 | Chưa tới ngày 20 |

Gợi ý cú pháp:

```csharp
private static DateOnly NextMonthly(int dueDay, DateOnly today)
{
    var candidate = new DateOnly(today.Year, today.Month, dueDay);

    if (candidate < today)
    {
        var nextMonth = today.AddMonths(1);
        candidate = new DateOnly(nextMonth.Year, nextMonth.Month, dueDay);
    }

    return candidate;
}
```

`AddMonths(1)` từ 19/12/2026 ra 19/01/2027 — đúng cả khi qua năm.

So sánh ngày: `candidate < today` nghĩa là kỳ tháng này đã qua.

### WEEKLY

`dueDay`: `1` = thứ Hai, `7` = Chủ nhật.

`DateOnly.DayOfWeek` trả `DayOfWeek.Monday` … `DayOfWeek.Sunday`.  
`DayOfWeek.Sunday` = 0, `Monday` = 1 — **không** trùng `dueDay` của mình. Bạn phải tự map.

Ý tưởng: từ `today`, tiến 0..6 ngày đến khi gặp đúng thứ.

```csharp
var date = today;
for (var i = 0; i < 7; i++)
{
    // nếu date đúng thứ dueDay thì return date
    date = date.AddDays(1);
}
```

`for` chạy biến `i` từ 0 đến 6.

### YEARLY

Phase 1 **bắt buộc MONTHLY**. WEEKLY / YEARLY làm nếu còn sức.

YEARLY cần thêm tháng đến hạn: SRS đã có field `dueMonth` (1–12). Phase 1 chưa bắt buộc; Phase 1b sẽ thêm cùng với test.

### Khung `Domain/DueDateCalculator.cs`

```csharp
namespace BillCycle.Domain;

public static class DueDateCalculator
{
    public static DateOnly NextDueDate(BillingCycle cycle, int dueDay, DateOnly today)
    {
        // TODO: switch theo cycle
        throw new NotImplementedException();
    }

    private static DateOnly NextMonthly(int dueDay, DateOnly today)
    {
        // TODO
        throw new NotImplementedException();
    }
}
```

`static class` = không `new DueDateCalculator()`.  
`private` = chỉ dùng trong class này.  
`throw new NotImplementedException()` = chỗ chưa viết; xóa khi đã `return`.

Thử trong `Program.cs`:

```csharp
var today = new DateOnly(2026, 12, 19);
Console.WriteLine(DueDateCalculator.NextDueDate(BillingCycle.Monthly, 15, today));
// kỳ vọng: 15/01/2027  (in mặc định có thể là 01/15/2027 tùy máy — Bước 6 format dd/MM/yyyy)
Console.WriteLine(DueDateCalculator.NextDueDate(BillingCycle.Monthly, 20, today));
// kỳ vọng: 20/12/2026
```

Khi `Bill` đã có calculator, bỏ dòng tạm `NextDueDate = today` ở Bước 3.

---

## Bước 5 — `List<Bill>` trong bộ nhớ

`List<Bill>` = danh sách nhiều hóa đơn, thêm/bớt được.

```csharp
var bills = new List<Bill>();
bills.Add(bill);
Console.WriteLine(bills.Count);   // số phần tử
```

Duyệt:

```csharp
foreach (var item in bills)
{
    Console.WriteLine(item.Name);
}
```

Tìm tên trùng (không phân biệt hoa thường):

```csharp
var exists = bills.Any(b =>
    string.Equals(b.Name, name.Trim(), StringComparison.OrdinalIgnoreCase));
```

- `Any` = có ít nhất một phần tử thỏa điều kiện
- `b => ...` = lambda, đọc là “với mỗi bill b”
- Cần `using` nếu chưa có: với `ImplicitUsings`, LINQ thường đã sẵn

Tắt app thì list mất — đúng Phase 1. Lưu DB là Phase 2.

### Khung `Domain/BillBook.cs`

```csharp
namespace BillCycle.Domain;

public class BillBook
{
    private readonly List<Bill> _bills = new();

    public IReadOnlyList<Bill> All => _bills;

    public void Add(Bill bill)
    {
        // TODO: nếu trùng tên thì throw ArgumentException
        // TODO: _bills.Add(bill)
    }

    public List<Bill> DueWithin(DateOnly today, int days)
    {
        var until = today.AddDays(days);
        // TODO: trả các bill Active có NextDueDate <= until
        //       gồm cả quá hạn: NextDueDate < today
        return new List<Bill>();
    }
}
```

`private readonly` = chỉ class này sửa list; `readonly` = không gán list khác sau khi tạo.  
`IReadOnlyList<Bill>` = bên ngoài xem được, không `Add` thẳng vào list nội bộ.  
`=> _bills` = property chỉ đọc, viết ngắn.

Lọc bằng `foreach` cũng được; LINQ ngắn hơn:

```csharp
return _bills
    .Where(b => b.Status == BillStatus.Active && b.NextDueDate <= until)
    .OrderBy(b => b.NextDueDate)
    .ToList();
```

Ba hóa đơn mẫu:

| Tên | Category | Amount | Cycle | DueDay |
|-----|----------|--------|-------|--------|
| Tiền nhà | `NhaO` | `8000000m` | `Monthly` | 5 |
| Internet VNPT | `TienIch` | `250000m` | `Monthly` | 15 |
| Netflix | `GiaiTri` | `260000m` | `Monthly` | 20 |

---

## Bước 6 — Menu console

### Đọc chữ từ bàn phím

```csharp
Console.Write("Chọn: ");
string? line = Console.ReadLine();
```

`string?` = có thể `null` (hết input). Phase 1: nếu `null` thì coi như thoát.

Đổi chữ thành số, không crash:

```csharp
if (!int.TryParse(line, out var choice))
{
    Console.WriteLine("Hãy nhập số.");
    continue;   // quay lại đầu vòng while
}
```

`TryParse` trả `false` nếu `"abc"`; không ném lỗi. `out var choice` nhận số khi thành công.

### Vòng menu

```csharp
while (true)
{
    Console.WriteLine("BillCycle");
    Console.WriteLine("1. Thêm hóa đơn");
    Console.WriteLine("2. Xem danh sách");
    Console.WriteLine("3. Xem đến hạn 7 ngày");
    Console.WriteLine("0. Thoát");

    // đọc choice
    // switch (choice)
    //   1 -> thêm
    //   2 -> list
    //   3 -> due
    //   0 -> return;  // kết thúc Program
}
```

`while (true)` = lặp mãi đến khi `return` hoặc `break`.

### `try / catch` khi thêm hóa đơn

```csharp
try
{
    var bill = new Bill(...);
    book.Add(bill);
    Console.WriteLine("Đã thêm.");
}
catch (ArgumentException ex)
{
    Console.WriteLine(ex.Message);  // in câu tiếng Việt, app không tắt
}
```

Không có `try/catch`, `throw` sẽ làm `dotnet run` dừng với chữ đỏ.

### In tiền và ngày kiểu Việt Nam

Đầu `Program.cs`:

```csharp
using System.Globalization;
using BillCycle.Domain;
```

```csharp
var vi = new CultureInfo("vi-VN");
Console.WriteLine($"{bill.Amount.ToString("N0", vi)} ₫");
// 250000 -> 250.000 ₫

Console.WriteLine(bill.NextDueDate.ToString("dd/MM/yyyy"));
// 15/01/2027
```

### Đọc từng field khi thêm

```csharp
Console.Write("Tên: ");
var name = Console.ReadLine() ?? "";

Console.Write("Số tiền: ");
if (!decimal.TryParse(Console.ReadLine(), NumberStyles.Number, vi, out var amount))
{
    Console.WriteLine("Số tiền không hợp lệ.");
    continue;
}
```

`?? ""` = nếu `ReadLine` null thì dùng chuỗi rỗng.

Chu kỳ Phase 1 có thể hỏi `1=Weekly, 2=Monthly, 3=Yearly` rồi map sang enum.

### Cửa sổ 7 ngày

Hôm nay 19/12/2026:

- Cửa sổ: 19/12 → 26/12
- Netflix hạn 20/12 → hiện
- Internet hạn 15/01/2027 → không hiện
- Tiền nhà hạn 05/01/2027 → không hiện

Nếu bạn chạy vào ngày khác, tính từ **hôm nay thật**. Journal ghi ngày bạn chạy.

---

## Bước 7 — Tự kiểm tra

Đóng terminal, mở terminal mới:

```bash
cd ~/Documents/twinstack-lab/csharp
dotnet run
```

Làm lần lượt:

1. Thêm 3 hóa đơn mẫu
2. Xem danh sách — đủ 3 dòng, tiền dạng `250.000 ₫`, ngày `dd/MM/yyyy`
3. Thêm lại `Internet VNPT` → bị từ chối vì trùng tên, menu vẫn hiện
4. Thêm amount `0` → báo lỗi, app vẫn chạy
5. Xem đến hạn 7 ngày — đối chiếu Bước 4 và Bước 6

Build riêng nếu muốn xem lỗi compile:

```bash
dotnet build
```

---

## Bước 8 — Journal

Thêm vào [`diff-journal.md`](diff-journal.md) bằng lời của bạn:

```markdown
## YYYY-MM-DD — Phase 1 — Domain + console
- enum khác string chỗ nào: ...
- decimal khác double vì: ...
- NextDueDate MONTHLY mình tính thế nào: ...
- try/catch giúp menu thế nào: ...
- Chỗ còn chưa hiểu: ...
```

Không copy đoạn hướng dẫn này.

---

## Checklist Phase 1

- [ ] Project tên BillCycle, `dotnet run` vào menu
- [ ] Có 3 enum + class `Bill` + `DueDateCalculator` + `BillBook`
- [ ] Thêm / list 3 hóa đơn mẫu
- [ ] Validation amount, dueDay, tên trùng; lỗi không làm app crash
- [ ] NextDueDate MONTHLY đúng với ngày chạy
- [ ] Cửa sổ 7 ngày lọc đúng
- [ ] Journal ≥ 5 dòng

Xong hết thì sang Phase 2: lưu SQLite. Chưa làm web.
