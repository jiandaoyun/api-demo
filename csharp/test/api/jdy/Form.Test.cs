/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using Src.Api.Jdy;
using Src.Base;

namespace Test;

[Collection("Form")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class FormTest
{
    private static FormApiClient api = new FormApiClient(Global.Host, Global.ApiKey);

    [RequiresConfigFact(typeof(Global), "未配置测试专用 Global.AppId / Global.EntryId，跳过 FormTest", nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test1()
    {
        var formWidgets = await api.formWidgets(Global.AppId, Global.EntryId);
        Assert.True(formWidgets != null);
        Console.WriteLine(formWidgets);
    }
}