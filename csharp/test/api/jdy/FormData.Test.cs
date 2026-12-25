/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using Src.Api.Jdy;
using Src.Base;

namespace Test;

[Collection("FormData")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class FormDataTest
{
    private const string MissingConfigReason = "未配置测试专用 Global.AppId / Global.EntryId，跳过 FormDataTest";

    public static IDictionary<string, object> emptyData = new Dictionary<string, object>();

    public static string dataId = "";
    public static List<string> dataIds = new List<string>();

    private static FormDataApiClient api = new FormDataApiClient(Global.Host, Global.ApiKey);

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test1()
    {
        var formData = await api.singleDataCreate(Global.AppId, Global.EntryId, emptyData, new Dictionary<string, object>());
        Assert.True(formData != null);
        Console.WriteLine(formData);
        dataId = formData.Value.GetProperty("data").GetProperty("_id").GetString() ?? "";
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test2()
    {
        var formData = await api.singleDataQuery(Global.AppId, Global.EntryId, dataId);
        Assert.True(formData != null);
        Console.WriteLine(formData);
        Assert.Equal(dataId, formData.Value.GetProperty("data").GetProperty("_id").GetString());
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test3()
    {
        var formData = await api.singleDataUpdate(Global.AppId, Global.EntryId, dataId, emptyData, new Dictionary<string, object>());
        Assert.True(formData != null);
        Console.WriteLine(formData);
        Assert.Equal(dataId, formData.Value.GetProperty("data").GetProperty("_id").GetString());
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test4()
    {
        var response = await api.singleDataRemove(Global.AppId, Global.EntryId, dataId, new Dictionary<string, object>());
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test5()
    {
        IDictionary<string, object>[] batchData = { emptyData, emptyData };
        var response = await api.batchDataCreate(Global.AppId, Global.EntryId, batchData, new Dictionary<string, object>());
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
        Assert.Equal(2, response.Value.GetProperty("success_count").GetInt64());
        foreach (JsonElement element in response.Value.GetProperty("success_ids").EnumerateArray())
        {
            string? id = element.GetString();
            if (id != null)
            {
                dataIds.Add(id);
            }
        }
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test6()
    {
        var option = new Dictionary<string, object>
        {
            { "limit", 2 }
        };
        var response = await api.batchDataQuery(Global.AppId, Global.EntryId, option);
        Assert.True(response != null);
        Assert.Equal(2, response.Value.GetProperty("data").GetArrayLength());
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test7()
    {
        var response = await api.batchDataUpdate(Global.AppId, Global.EntryId, dataIds.ToArray(), emptyData, new Dictionary<string, object>());
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
        Assert.Equal(2, response.Value.GetProperty("success_count").GetInt64());
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test8()
    {
        var response = await api.batchDataRemove(Global.AppId, Global.EntryId, dataIds.ToArray());
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
        Assert.Equal(2, response.Value.GetProperty("success_count").GetInt64());
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test9()
    {
        IDictionary<string, object>[] batchData = { emptyData, emptyData };
        var createResp = await api.batchDataCreate(Global.AppId, Global.EntryId, batchData, new Dictionary<string, object>());
        Assert.True(createResp != null);
        List<string> hardDeleteIds = new List<string>();
        foreach (JsonElement element in createResp.Value.GetProperty("success_ids").EnumerateArray())
        {
            string? id = element.GetString();
            if (id != null)
            {
                hardDeleteIds.Add(id);
            }
        }

        var response = await api.batchDataHardRemove(Global.AppId, Global.EntryId, hardDeleteIds.ToArray());
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
        Assert.Equal(2, response.Value.GetProperty("success_count").GetInt64());
        Console.WriteLine(response);
    }
}