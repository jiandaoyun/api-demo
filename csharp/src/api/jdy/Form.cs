/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Jdy;

public class FormApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1", "v2", "v5" };
    private readonly static string defaultVersion = "v5";

    public FormApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 表单字段查询接口
     */
    public async Task<JsonElement?> formWidgets(string appId, string entryId)
    {
        this.checkVersion();
        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" }
        };

        if (base.version == "v1" || base.version == "v2")
        {
            requestOption["path"] = $"app/{appId}/entry/{entryId}/widgets";
        }
        else
        {
            requestOption["path"] = "app/entry/widget/list";
            requestOption["payload"] = new Dictionary<string, object>
            {
                { "app_id", appId },
                { "entry_id", entryId }
            };
        }

        return await this.doRequest(requestOption);
    }
}