/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Arch;

public class MemberApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1", "v2", "v5", "v6" };
    private readonly static string defaultVersion = "v6";

    public MemberApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 获取部门成员（递归）
     */
    public async Task<JsonElement?> deptMemberList(long deptNo, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string version;
        string path;
        if (base.version == "v1" || base.version == "v2")
        {
            version = base.version;
            path = $"department/{deptNo}/member_list";
        }
        else
        {
            // v6 降级为 v5
            version = "v5";
            path = "corp/department/user/list";
            payload["dept_no"] = deptNo;
            if (payload.TryGetValue("hasChild", out object? hasChild) && !payload.ContainsKey("has_child"))
            {
                payload["has_child"] = hasChild;
                payload.Remove("hasChild");
            }
        }

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", version },
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 获取成员
     */
    public async Task<JsonElement?> userInfo(string username)
    {
        this.checkVersion();
        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" }
        };

        if (base.version == "v1" || base.version == "v2")
        {
            requestOption["path"] = $"user/{username}/user_retrieve";
        }
        else
        {
            requestOption["path"] = "corp/user/get";
            requestOption["payload"] = new Dictionary<string, object>
            {
                { "username", username }
            };
        }

        return await this.doRequest(requestOption);
    }

    /**
     * 创建成员
     */
    public async Task<JsonElement?> userCreate(string name, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["name"] = name;

        string version;
        string path;
        if (base.version == "v1" || base.version == "v2")
        {
            // v1 无创建成员接口，自动使用 v2
            version = "v2";
            path = "user/create";
        }
        else
        {
            version = base.version;
            path = "corp/user/create";
        }

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", version },
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 更新成员
     */
    public async Task<JsonElement?> userUpdate(string username, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string version;
        string path;
        if (base.version == "v1" || base.version == "v2")
        {
            // v1 无更新成员接口，自动使用 v2
            version = "v2";
            path = $"user/{username}/update";
        }
        else
        {
            version = base.version;
            path = "corp/user/update";
            payload["username"] = username;
        }

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", version },
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 删除成员
     */
    public async Task<JsonElement?> userDelete(string username)
    {
        this.checkVersion();
        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" }
        };

        if (base.version == "v1" || base.version == "v2")
        {
            // v1 无删除成员接口，自动使用 v2
            requestOption["version"] = "v2";
            requestOption["path"] = $"user/{username}/delete";
        }
        else
        {
            requestOption["version"] = base.version;
            requestOption["path"] = "corp/user/delete";
            requestOption["payload"] = new Dictionary<string, object>
            {
                { "username", username }
            };
        }

        return await this.doRequest(requestOption);
    }

    /**
     * 批量删除成员
     */
    public async Task<JsonElement?> userBatchDelete(string[] usernames)
    {
        this.checkVersion();
        string version;
        string path;
        if (base.version == "v1" || base.version == "v2")
        {
            // v1 无批量删除成员接口，自动使用 v2
            version = "v2";
            path = "user/batch_delete";
        }
        else
        {
            version = base.version;
            path = "corp/user/batch_delete";
        }

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "usernames", usernames }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", version },
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 批量导入成员
     */
    public async Task<JsonElement?> userImport(IDictionary<string, object>[] users)
    {
        this.checkVersion();
        string version;
        string path;
        if (base.version == "v1" || base.version == "v2")
        {
            // v1 无批量导入成员接口，自动使用 v2
            version = "v2";
            path = "user/import";
        }
        else
        {
            version = base.version;
            path = "corp/user/import";
        }

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "users", users }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", version },
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 获取成员自定义字段列表（v6）
     */
    public async Task<JsonElement?> userFieldList(IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v6" },
            { "method", "POST" },
            { "path", "corp/user/field/list" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}