# Cheatsheet nhanh Java ↔ C#

| Việc cần làm | Java | C# |
|--------------|------|-----|
| Khai báo list | `List<T> xs = new ArrayList<>();` | `var xs = new List<T>();` |
| Filter | `.stream().filter(...).toList()` | `.Where(...).ToList()` |
| Map | `.stream().map(...).toList()` | `.Select(...).ToList()` |
| Sum decimal | `BigDecimal` + reduce | `decimal` + `.Sum()` |
| Read file text | `Files.readString(path)` | `File.ReadAllText(path)` |
| Parse JSON | Jackson `ObjectMapper` | `JsonSerializer.Deserialize` |
| Nullable string | `@Nullable` / Optional | `string?` |
| String format | `String.format` / formatted | `$"..."` interpolation |
| Package | `com.example.app` | `Example.App` |
| Visibility | `public` `private` `protected` *(package)* | `public` `private` `protected` `internal` |
| Entry | `public static void main(String[] args)` | `static void Main` hoặc top-level |
| Async HTTP | `HttpClient` + CompletableFuture | `HttpClient` + `async/await` |
| Unit test | `@Test` JUnit 5 | `[Fact]` xUnit |
