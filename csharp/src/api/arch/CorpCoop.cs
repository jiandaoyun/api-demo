/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/15
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Arch;

public class CorpCoopApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v4", "v5" };
    private readonly static string defaultVersion = "v5";

    public CorpCoopApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 列出我连接的企业
     */
    public async Task<JsonElement?> corpCoopDepartList(IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path = base.version == "v4"
            ? "corp_coop/guest/department_list"
            : "corp/guest/department/list";

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 列出我连接的企业对接人
     */
    public async Task<JsonElement?> corpCoopMemberList(IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path = base.version == "v4"
            ? "corp_coop/guest/member_list"
            : "corp/guest/user/list";

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 列出我连接的企业对接人详细信息
     */
    public async Task<JsonElement?> corpCoopUserInfo(string username)
    {
        this.checkVersion();
        string path = base.version == "v4"
            ? "corp_coop/guest/user_retrieve"
            : "corp/guest/user/get";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "username", username }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

}