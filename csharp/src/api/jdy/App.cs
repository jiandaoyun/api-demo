/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/01
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Jdy;

public class AppApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1", "v5" };
    private readonly static string defaultVersion = "v5";

    public AppApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 用户应用查询接口
     */
    public async Task<JsonElement?> appList(IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path = base.version == "v1" ? "app/retrieve_all" : "app/list";

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 用户表单查询接口
     */
    public async Task<JsonElement?> entryList(string appId, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path;
        if (base.version == "v1")
        {
            path = $"app/{appId}/entry_retrieve";
        }
        else
        {
            path = "app/entry/list";
            payload["app_id"] = appId;
        }

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}