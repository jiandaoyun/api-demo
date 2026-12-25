/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using Src.Api.Platform;
using Src.Base;

namespace Test;

[Collection("AuditLog")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class AuditLogTest
{
    private static AuditLogApiClient api = new AuditLogApiClient(Global.Host, Global.ApiKey);
    private static string auditDomain = "login";

    [Fact]
    public async Task Test1AuditLogDomains()
    {
        var response = await api.auditLogDomains();
        Assert.True(response != null);
        if (response.Value.TryGetProperty("domains", out JsonElement domains)
            && domains.ValueKind == JsonValueKind.Array
            && domains.GetArrayLength() > 0
            && domains[0].TryGetProperty("domain", out JsonElement domainEl))
        {
            string? firstDomain = domainEl.GetString();
            if (!string.IsNullOrEmpty(firstDomain))
            {
                auditDomain = firstDomain;
            }
        }
        Console.WriteLine(response);
    }

    [Fact]
    public async Task Test2AuditLogList()
    {
        DateTime end = DateTime.UtcNow;
        DateTime start = end.AddDays(-7);
        var timeRange = new Dictionary<string, object>
        {
            { "start", start.ToString("yyyy-MM-ddTHH:mm:ss.fffZ") },
            { "end", end.ToString("yyyy-MM-ddTHH:mm:ss.fffZ") }
        };
        var option = new Dictionary<string, object>
        {
            { "limit", 20 }
        };
        var response = await api.auditLogList(auditDomain, timeRange, option);
        Assert.True(response != null);
        Console.WriteLine(response);
    }
}
