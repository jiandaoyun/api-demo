/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using System.Collections;
using System.Reflection;

namespace Test;

/// <summary>
/// 在指定静态配置字段未填写时，通过 xUnit 原生 Skip 机制标记测试为“已跳过”，
/// 避免直接 return 被测试框架误记为“通过”。
/// </summary>
public sealed class RequiresConfigFactAttribute : FactAttribute
{
    public RequiresConfigFactAttribute(Type configType, string reason, params string[] fieldNames)
    {
        foreach (string fieldName in fieldNames)
        {
            const BindingFlags flags = BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Static;
            FieldInfo? field = configType.GetField(fieldName, flags);
            object? value;
            if (field != null)
            {
                value = field.GetValue(null);
            }
            else
            {
                PropertyInfo? prop = configType.GetProperty(fieldName, flags);
                if (prop == null)
                {
                    Skip = reason;
                    return;
                }
                value = prop.GetValue(null);
            }

            if (IsUnconfigured(value))
            {
                Skip = reason;
                return;
            }
        }
    }

    private static bool IsUnconfigured(object? value)
    {
        return value switch
        {
            null => true,
            bool b => !b,
            string s => string.IsNullOrWhiteSpace(s),
            int i => i <= 0,
            long l => l <= 0,
            string[] arr => arr.Length == 0 || Array.TrueForAll(arr, string.IsNullOrWhiteSpace),
            ICollection c => c.Count == 0,
            _ => false
        };
    }
}
