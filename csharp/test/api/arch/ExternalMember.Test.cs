/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using Src.Api.Arch;
using Src.Base;

namespace Test;

[Collection("ExternalMember")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class ExternalMemberTest
{
    private static ExternalMemberApiClient api = new ExternalMemberApiClient(Global.Host, Global.ApiKey);

    // 外部用户接口依赖已存在的外部用户，默认留空时由 xUnit 标记为“已跳过”，按需配置后再运行
    private static readonly string externalUsername = "";

    [RequiresConfigFact(typeof(ExternalMemberTest), "未配置 externalUsername，跳过 userInfo", nameof(externalUsername))]
    public async Task Test1UserInfo()
    {
        var response = await api.userInfo(externalUsername);
        Assert.True(response != null);
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(ExternalMemberTest), "未配置 externalUsername，跳过 userUpdate", nameof(externalUsername))]
    public async Task Test2UserUpdate()
    {
        var option = new Dictionary<string, object>
        {
            { "name", "外部测试用户" }
        };
        var response = await api.userUpdate(externalUsername, option);
        Assert.True(response != null);
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(ExternalMemberTest), "未配置 externalUsername，跳过 userDelete", nameof(externalUsername))]
    public async Task Test3UserDelete()
    {
        var response = await api.userDelete(externalUsername);
        Assert.True(response != null);
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(ExternalMemberTest), "未配置 externalUsername，跳过 userBatchDelete", nameof(externalUsername))]
    public async Task Test4UserBatchDelete()
    {
        var response = await api.userBatchDelete(new[] { externalUsername });
        Assert.True(response != null);
        Console.WriteLine(response);
    }
}
