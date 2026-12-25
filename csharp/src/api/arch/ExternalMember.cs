/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Arch;

public class ExternalMemberApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v6" };
    private readonly static string defaultVersion = "v6";

    public ExternalMemberApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 获取外部用户信息
     */
    public async Task<JsonElement?> userInfo(string username)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "username", username }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp/external/user/get" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 修改外部用户
     */
    public async Task<JsonElement?> userUpdate(string username, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp/external/user/update" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 删除外部用户
     */
    public async Task<JsonElement?> userDelete(string username)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "username", username }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp/external/user/delete" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 批量删除外部用户
     */
    public async Task<JsonElement?> userBatchDelete(string[] usernames)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "usernames", usernames }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp/external/user/batch_delete" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}
