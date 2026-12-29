/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using Src.Api.Jdy;
using Src.Base;
using System.Text;

namespace Test;

[Collection("File")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class FileTest
{
    private const string MissingConfigReason = "未配置测试专用 Global.AppId / Global.EntryId，跳过 FileTest";

    public static string transactionId = "87cd7d71-c6df-4281-9927-469094395677";
    public static string token = "";
    public static string url = "";

    private static FileApiClient api = new FileApiClient(Global.Host, Global.ApiKey);

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test1()
    {
        var response = await api.uploadToken(Global.AppId, Global.EntryId, transactionId);
        Assert.True(response != null);
        Assert.Equal(100, response.Value.GetProperty("token_and_url_list").GetArrayLength());
        token = response.Value.GetProperty("token_and_url_list")[0].GetProperty("token").GetString() ?? "";
        url = response.Value.GetProperty("token_and_url_list")[0].GetProperty("url").GetString() ?? "";
        Console.WriteLine(url);
        Console.WriteLine(token);
    }

    [RequiresConfigFact(typeof(Global), MissingConfigReason, nameof(Global.AppId), nameof(Global.EntryId))]
    public async Task Test2()
    {
        string tempPath = Path.Combine(Path.GetTempPath(), $"jdy_upload_{Guid.NewGuid():N}.txt");
        try
        {
            await File.WriteAllBytesAsync(tempPath, Encoding.ASCII.GetBytes("upload file"));
            using FileStream file = new FileStream(tempPath, FileMode.Open, FileAccess.Read);
            var response = await api.uploadFile(url, token, file);
            Assert.True(response != null);
            Console.WriteLine(response);
        }
        finally
        {
            if (File.Exists(tempPath))
            {
                File.Delete(tempPath);
            }
        }
    }
}
