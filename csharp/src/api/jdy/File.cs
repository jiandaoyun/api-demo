/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/

using System.Text.Json;
using Src.Base;

namespace Src.Api.Jdy;

public class FileApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1", "v5" };
    private readonly static string defaultVersion = "v5";

    public HttpClient UploadHttpClient { get; set; } = Global.UploadHttpClient;

    public FileApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
    {
    }

    private void checkVersion()
    {
        if (Array.IndexOf(validVersions, base.version) == -1)
        {
            base.version = defaultVersion;
        }
    }

    public new async Task<JsonElement?> doRequest(IDictionary<string, object> option)
    {
        this.checkVersion();
        return await base.doRequest(option);
    }

    /**
     * 获取文件上传凭证和上传地址接口
     */
    public async Task<JsonElement?> uploadToken(string appId, string entryId, string transactionId)
    {
        this.checkVersion();
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "transaction_id", transactionId }
        };

        string path;
        if (base.version == "v1")
        {
            path = $"app/{appId}/entry/{entryId}/file/get_upload_token";
        }
        else
        {
            path = "app/entry/file/get_upload_token";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 文件上传接口
     */
    public async Task<JsonElement?> uploadFile(string url, string token, FileStream file)
    {
        using MultipartFormDataContent formData = new MultipartFormDataContent();
        formData.Add(new StringContent(token), "token");
        formData.Add(new StreamContent(file), "file", Path.GetFileName(file.Name));

        using HttpResponseMessage response = await this.UploadHttpClient.PostAsync(url, formData);
        string body = await response.Content.ReadAsStringAsync();
        if (!response.IsSuccessStatusCode)
        {
            throw ApiException.FromResponse(response.StatusCode, body, response.ReasonPhrase);
        }

        if (string.IsNullOrWhiteSpace(body))
        {
            return null;
        }

        return JsonSerializer.Deserialize<JsonElement>(body);
    }
}