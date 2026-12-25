/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/01
*/

using Src.Api.Jdy;
using Src.Base;

namespace Test;

[Collection("App")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class AppTest
{
    private static AppApiClient api = new AppApiClient(Global.Host, Global.ApiKey);

    [Fact]
    public async Task TestAppList()
    {
        var appList = await api.appList(new Dictionary<string, object>());
        Assert.True(appList != null);
        Console.WriteLine(appList);
    }

    [RequiresConfigFact(typeof(Global), "未配置测试专用 Global.AppId，跳过 TestEntryList", nameof(Global.AppId))]
    public async Task TestEntryList()
    {
        var entryList = await api.entryList(Global.AppId, new Dictionary<string, object>());
        Assert.True(entryList != null);
        Console.WriteLine(entryList);
    }
}