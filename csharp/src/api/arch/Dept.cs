/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/15
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Arch;

public class DeptApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v2", "v5", "v6" };
    private readonly static string defaultVersion = "v6";

    public DeptApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * （递归）获取部门列表
     */
    public async Task<JsonElement?> deptList(long deptNo, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path;
        if (base.version == "v2")
        {
            path = $"department/{deptNo}/department_list";
        }
        else
        {
            path = "corp/department/list";
            payload["dept_no"] = deptNo;
            if (payload.TryGetValue("hasChild", out object? hasChild) && !payload.ContainsKey("has_child"))
            {
                payload["has_child"] = hasChild;
                payload.Remove("hasChild");
            }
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
     * 创建部门
     */
    public async Task<JsonElement?> deptCreate(string name, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["name"] = name;

        string path = base.version == "v2" ? "department/create" : "corp/department/create";

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 更新部门（仅修改名称）
     */
    public async Task<JsonElement?> deptUpdate(long deptNo, string name)
    {
        IDictionary<string, object> option = new Dictionary<string, object>
        {
            { "name", name }
        };
        return await this.deptUpdate(deptNo, option);
    }

    /**
     * 更新部门
     */
    public async Task<JsonElement?> deptUpdate(long deptNo, IDictionary<string, object> option)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path;
        if (base.version == "v2")
        {
            path = $"department/{deptNo}/update";
        }
        else
        {
            path = "corp/department/update";
            payload["dept_no"] = deptNo;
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
     * 删除部门
     */
    public async Task<JsonElement?> deptDelete(long deptNo)
    {
        this.checkVersion();
        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" }
        };

        if (base.version == "v2")
        {
            requestOption["version"] = "v2";
            requestOption["path"] = $"department/{deptNo}/delete";
        }
        else
        {
            // v6 降级为 v5
            requestOption["version"] = "v5";
            requestOption["path"] = "corp/department/delete";
            requestOption["payload"] = new Dictionary<string, object>
            {
                { "dept_no", deptNo }
            };
        }

        return await this.doRequest(requestOption);
    }

    /**
     * 根据集成模式通讯录的部门ID获取部门编号
     */
    public async Task<JsonElement?> deptByIntegrateId(string integrateId)
    {
        this.checkVersion();
        string path = base.version == "v2"
            ? "department/get_deptno_by_integrateid"
            : "corp/department/dept_no/get";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "integrate_id", integrateId }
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
     * 全量导入部门
     */
    public async Task<JsonElement?> departmentImport(IDictionary<string, object>[] departments)
    {
        this.checkVersion();
        string version = base.version == "v2" ? "v2" : "v5";
        string path = base.version == "v2" ? "department/import" : "corp/department/import";

        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "departments", departments }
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
     * 获取部门主管列表（v6）
     */
    public async Task<JsonElement?> deptManagerGet(long deptNo)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "dept_no", deptNo }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v6" },
            { "method", "POST" },
            { "path", "corp/department/manager/get" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 设置部门主管（v6）
     */
    public async Task<JsonElement?> deptManagerUpdate(long deptNo, string[] managers)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "dept_no", deptNo },
            { "managers", managers }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v6" },
            { "method", "POST" },
            { "path", "corp/department/manager/update" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}