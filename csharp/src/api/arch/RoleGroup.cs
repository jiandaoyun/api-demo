/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Arch;

public class RoleGroupApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v2", "v5" };
    private readonly static string defaultVersion = "v5";

    public RoleGroupApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 角色组列表
     */
    public async Task<JsonElement?> roleGroupList(IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path = base.version == "v2" ? "role_group/list" : "corp/role_group/list";

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 创建角色组
     */
    public async Task<JsonElement?> roleGroupCreate(string name)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role_group/create" : "corp/role_group/create";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "name", name }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 更新角色组
     */
    public async Task<JsonElement?> roleGroupUpdate(long roleGroupNo, string name)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role_group/update" : "corp/role_group/update";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "role_group_no", roleGroupNo },
            { "name", name }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 删除自建角色组
     */
    public async Task<JsonElement?> roleGroupDelete(long roleGroupNo)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role_group/delete" : "corp/role_group/delete";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "role_group_no", roleGroupNo }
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