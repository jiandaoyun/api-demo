/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Jdy;

public class FormDataApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1", "v2", "v3", "v4", "v5" };
    private readonly static string defaultVersion = "v5";

    public FormDataApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 新建单条数据接口
     */
    public async Task<JsonElement?> singleDataCreate(string appId, string entryId, IDictionary<string, object> data, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path;
        if (base.version == "v5")
        {
            path = "app/entry/data/create";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            path = $"app/{appId}/entry/{entryId}/data_create";
        }
        payload["data"] = data;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 查询单条数据接口
     */
    public async Task<JsonElement?> singleDataQuery(string appId, string entryId, string dataId)
    {
        this.checkVersion();
        string version = base.version;
        string path;
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "data_id", dataId }
        };

        if (base.version == "v5")
        {
            path = "app/entry/data/get";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            // 没有 v3，默认降级为 v2
            if (version == "v3")
            {
                version = "v2";
            }
            path = $"app/{appId}/entry/{entryId}/data_retrieve";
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
     * 修改单条数据接口
     */
    public async Task<JsonElement?> singleDataUpdate(string appId, string entryId, string dataId, IDictionary<string, object> data, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string path;
        if (base.version == "v5")
        {
            path = "app/entry/data/update";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            path = $"app/{appId}/entry/{entryId}/data_update";
        }
        payload["data"] = data;
        payload["data_id"] = dataId;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", path },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 删除单条数据接口
     */
    public async Task<JsonElement?> singleDataRemove(string appId, string entryId, string dataId, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string version;
        string path;
        if (base.version == "v5")
        {
            version = "v5";
            path = "app/entry/data/delete";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            version = "v1";
            path = $"app/{appId}/entry/{entryId}/data_delete";
        }
        payload["data_id"] = dataId;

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
     * 新建多条数据接口
     */
    public async Task<JsonElement?> batchDataCreate(string appId, string entryId, IDictionary<string, object>[] dataList, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string version;
        string path;
        if (base.version == "v5")
        {
            version = "v5";
            path = "app/entry/data/batch_create";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            version = "v1";
            path = $"app/{appId}/entry/{entryId}/data_batch_create";
        }
        payload["data_list"] = dataList;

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
     * 查询多条数据接口
     */
    public async Task<JsonElement?> batchDataQuery(string appId, string entryId, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string version = base.version;
        string path;
        if (base.version == "v5")
        {
            path = "app/entry/data/list";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            // 没有 v3，默认降级为 v2
            if (version == "v3")
            {
                version = "v2";
            }
            path = $"app/{appId}/entry/{entryId}/data";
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
     * 修改多条数据接口
     */
    public async Task<JsonElement?> batchDataUpdate(string appId, string entryId, string[] dataIds, IDictionary<string, object> data, IDictionary<string, object>? option = null)
    {
        this.checkVersion();
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        string version;
        string path;
        if (base.version == "v5")
        {
            version = "v5";
            path = "app/entry/data/batch_update";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            version = "v1";
            path = $"app/{appId}/entry/{entryId}/data_batch_update";
        }
        payload["data_ids"] = dataIds;
        payload["data"] = data;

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
     * 删除多条数据接口
     */
    public async Task<JsonElement?> batchDataRemove(string appId, string entryId, string[] dataIds)
    {
        this.checkVersion();
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "data_ids", dataIds }
        };

        string version;
        string path;
        if (base.version == "v5")
        {
            version = "v5";
            path = "app/entry/data/batch_delete";
            payload["app_id"] = appId;
            payload["entry_id"] = entryId;
        }
        else
        {
            version = "v1";
            path = $"app/{appId}/entry/{entryId}/data_batch_delete";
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
     * 硬删除多条数据接口
     */
    public async Task<JsonElement?> batchDataHardRemove(string appId, string entryId, string[] dataIds)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "app_id", appId },
            { "entry_id", entryId },
            { "data_ids", dataIds }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v5" },
            { "method", "POST" },
            { "path", "app/entry/data/batch_hard_delete" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}