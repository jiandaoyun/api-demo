/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using Src.Api.Platform;
using Src.Base;

namespace Test;

[Collection("CorpUsage")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class CorpUsageTest
{
    private static CorpUsageApiClient api = new CorpUsageApiClient(Global.Host, Global.ApiKey);

    [Fact]
    public async Task Test1UsageOverview()
    {
        var response = await api.usageOverview(new Dictionary<string, object>());
        Assert.True(response != null);
        Console.WriteLine(response);
    }

    [Fact]
    public async Task Test2UsageAppMetrics()
    {
        var option = new Dictionary<string, object>
        {
            { "limit", 10 }
        };
        var response = await api.usageAppMetrics(option);
        Assert.True(response != null);
        Console.WriteLine(response);
    }

    [Fact]
    public async Task Test3UsageMemberMetrics()
    {
        var option = new Dictionary<string, object>
        {
            { "limit", 10 }
        };
        var response = await api.usageMemberMetrics(option);
        Assert.True(response != null);
        Console.WriteLine(response);
    }
}
