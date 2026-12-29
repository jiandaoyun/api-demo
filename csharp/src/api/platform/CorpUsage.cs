/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Platform;

public class CorpUsageApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1" };
    private readonly static string defaultVersion = "v1";

    public CorpUsageApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 获取平台资源用量统计
     */
    public async Task<JsonElement?> usageOverview(IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp_usage/overview" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 获取应用资源用量统计
     */
    public async Task<JsonElement?> usageAppMetrics(IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp_usage/app_metrics" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 获取成员资源用量统计
     */
    public async Task<JsonElement?> usageMemberMetrics(IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "corp_usage/member_metrics" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}
