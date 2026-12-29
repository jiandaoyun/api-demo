/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using System.Text.Json;
using Src.Base;

namespace Src.Api.Jdy;

public class WorkflowApiClient : ApiClient
{
    private readonly static string[] validVersions = { "v1" };
    private readonly static string defaultVersion = "v1";

    public WorkflowApiClient(string host, string apiKey, string version = "") : base(host, apiKey, version)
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
     * 获取单条表单流程数据的审批意见
     */
    public async Task<JsonElement?> approvalComments(string appId, string entryId, string dataId, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", $"app/{appId}/entry/{entryId}/data/{dataId}/approval_comments" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 查询流程实例信息（v6）
     */
    public async Task<JsonElement?> instanceGet(string instanceId, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["instance_id"] = instanceId;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v6" },
            { "method", "POST" },
            { "path", "workflow/instance/get" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 查询流程日志（v1）
     */
    public async Task<JsonElement?> instanceLogs(string instanceId, string[] types, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["instance_id"] = instanceId;
        payload["types"] = types;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/instance/logs" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 结束流程实例（v1）
     */
    public async Task<JsonElement?> instanceClose(string instanceId)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "instance_id", instanceId }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/instance/close" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 激活流程实例（v1）
     */
    public async Task<JsonElement?> instanceActivate(string instanceId, int flowId)
    {
        IDictionary<string, object> payload = new Dictionary<string, object>
        {
            { "instance_id", instanceId },
            { "flow_id", flowId }
        };

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/instance/activate" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 查询我的待办（v6）
     */
    public async Task<JsonElement?> taskList(string username, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v6" },
            { "method", "POST" },
            { "path", "workflow/task/list" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 流程待办提交（v1）
     */
    public async Task<JsonElement?> taskApprove(string username, string instanceId, string taskId, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;
        payload["instance_id"] = instanceId;
        payload["task_id"] = taskId;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/task/approve" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 流程待办回退（v2）
     */
    public async Task<JsonElement?> taskRollback(string username, string instanceId, string taskId, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;
        payload["instance_id"] = instanceId;
        payload["task_id"] = taskId;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v2" },
            { "method", "POST" },
            { "path", "workflow/task/rollback" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 流程待办转交（v1）
     */
    public async Task<JsonElement?> taskTransfer(string username, string instanceId, string taskId, string transferUsername, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;
        payload["instance_id"] = instanceId;
        payload["task_id"] = taskId;
        payload["transfer_username"] = transferUsername;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/task/transfer" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 流程待办加签（v2）
     */
    public async Task<JsonElement?> taskAddSign(string username, string instanceId, string taskId, int addSignType, string[] addSignUsernames, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;
        payload["instance_id"] = instanceId;
        payload["task_id"] = taskId;
        payload["add_sign_type"] = addSignType;
        payload["add_sign_usernames"] = addSignUsernames;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v2" },
            { "method", "POST" },
            { "path", "workflow/task/add_sign" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 流程待办撤回（v2）
     */
    public async Task<JsonElement?> taskRevoke(string instanceId, string username, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["instance_id"] = instanceId;
        payload["username"] = username;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "version", "v2" },
            { "method", "POST" },
            { "path", "workflow/task/revoke" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 流程待办否决（v1）
     */
    public async Task<JsonElement?> taskReject(string instanceId, string taskId, string username, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["instance_id"] = instanceId;
        payload["task_id"] = taskId;
        payload["username"] = username;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/task/reject" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }

    /**
     * 查询抄送列表（v1）
     */
    public async Task<JsonElement?> ccList(string username, IDictionary<string, object>? option = null)
    {
        IDictionary<string, object> payload = option != null
            ? new Dictionary<string, object>(option)
            : new Dictionary<string, object>();
        payload["username"] = username;

        IDictionary<string, object> requestOption = new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "workflow/cc/list" },
            { "payload", payload }
        };
        return await this.doRequest(requestOption);
    }
}