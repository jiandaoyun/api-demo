/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Arch;

public class RoleApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v2", "v5" };
    private readonly static string defaultVersion = "v5";

    public RoleApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 角色列表
     */
    public async Task<JsonElement?> roleList(IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path = base.version == "v2" ? "role/list" : "corp/role/list";

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 角色创建
     */
    public async Task<JsonElement?> roleCreate(string name, long groupNo)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role/create" : "corp/role/create";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "name", name },
            { "group_no", groupNo }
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
     * 角色更新
     */
    public async Task<JsonElement?> roleUpdate(long roleNo, long groupNo, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role/update" : "corp/role/update";

        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["role_no"] = roleNo;
        payload["group_no"] = groupNo;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 角色删除
     */
    public async Task<JsonElement?> roleDelete(long roleNo)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role/delete" : "corp/role/delete";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "role_no", roleNo }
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
     * 列出角色下所有成员
     */
    public async Task<JsonElement?> roleMemberList(long roleNo, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role/member_list" : "corp/role/user/list";

        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["role_no"] = roleNo;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 为自建角色批量添加成员
     */
    public async Task<JsonElement?> roleAddMembers(long roleNo, string[] usernames)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role/add_members" : "corp/role/add_members";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "role_no", roleNo },
            { "usernames", usernames }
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
     * 为自建角色批量移除成员
     */
    public async Task<JsonElement?> roleRemoveMembers(long roleNo, string[] usernames)
    {
        this.checkVersion();
        string path = base.version == "v2" ? "role/remove_members" : "corp/role/remove_members";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "role_no", roleNo },
            { "usernames", usernames }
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