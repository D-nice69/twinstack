using System.Globalization;
using System.Resources;

namespace BillCycle.Application;

public static class Messages
{
    private static readonly ResourceManager Manager = new(
        "BillCycle.Application.Resources.Messages",
        typeof(Messages).Assembly);

    public static string Get(string key, params object[] args)
    {
        var text = Manager.GetString(key, CultureInfo.GetCultureInfo("vi-VN")) ?? key;
        return args.Length == 0 ? text : string.Format(CultureInfo.GetCultureInfo("vi-VN"), text, args);
    }
}
