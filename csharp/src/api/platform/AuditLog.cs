/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Platform;

public class AuditLogApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1" };
    private readonly static string defaultVersion = "v1";

    public AuditLogApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 获取审计日志类型定义
     */
    public async Task<JsonElement?> auditLogDomains()
    {
        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "audit_log/domains" },
            { "payload", new Dictionary<string, object>() }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 获取审计日志明细
     */
    public async Task<JsonElement?> auditLogList(string domain, IDictionary<string, object> timeRange, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["domain"] = domain;
        payload["time_range"] = timeRange;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "audit_log/list" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}
