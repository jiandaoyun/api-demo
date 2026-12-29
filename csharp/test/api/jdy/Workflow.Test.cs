/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using Src.Api.Jdy;
using Src.Base;

namespace Test;

[Collection("Workflow")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class WorkflowTest
{
    private static readonly FormDataApiClient formDataApi = new FormDataApiClient(Global.Host, Global.ApiKey);
    private static readonly WorkflowApiClient workflowApi = new WorkflowApiClient(Global.Host, Global.ApiKey);

    // 应用与流程表单 ID 统一复用 Global.AppId、Global.WorkflowEntryId；
    // 建议配置测试专用流程：发起 -> 审批 -> 结束；审批节点开启回退、转交、加签、否决权限。
    private static string AppId => Global.AppId;
    private static string WorkflowEntryId => Global.WorkflowEntryId;

    // 以下为流程专项操作配置，未配置时对应测试由 xUnit 标记为“已跳过”
    private static readonly string transferUsername = "";
    private static readonly string[] addSignUsernames = Array.Empty<string>();
    internal static readonly bool enableRevoke = false; // 流程允许发起人撤回后，再显式开启

    private static IDictionary<string, object> CommentOption() => new Dictionary<string, object>
    {
        { "comment", "workflow 接口集成测试" }
    };

    private static async Task<JsonElement> GetInstance(string instanceId)
    {
        var res = await workflowApi.instanceGet(instanceId, new Dictionary<string, object> { { "tasks_type", 1 } });
        Assert.NotNull(res);
        JsonElement instance = res!.Value;
        Assert.Equal(instanceId, instance.GetProperty("instance_id").GetString());
        Assert.Equal(AppId, instance.GetProperty("app_id").GetString());
        Assert.Equal(WorkflowEntryId, instance.GetProperty("form_id").GetString());
        return instance;
    }

    private static async Task<(string TaskId, string AssigneeUsername, int FlowId)> GetRunningTask(string instanceId, int flowId)
    {
        JsonElement instance = await GetInstance(instanceId);
        Assert.Equal(0, instance.GetProperty("status").GetInt32());

        var matches = new List<(string TaskId, string AssigneeUsername, int FlowId)>();
        if (instance.TryGetProperty("tasks", out JsonElement tasks) && tasks.ValueKind == JsonValueKind.Array)
        {
            foreach (JsonElement task in tasks.EnumerateArray())
            {
                if (task.GetProperty("status").GetInt32() == 0 && task.GetProperty("flow_id").GetInt32() == flowId)
                {
                    string taskId = task.GetProperty("task_id").GetString() ?? "";
                    string assignee = task.GetProperty("assignee").GetProperty("username").GetString() ?? "";
                    matches.Add((taskId, assignee, flowId));
                }
            }
        }

        // 示例要求每个节点只有一个负责人；多人会签需增加负责人筛选配置
        Assert.Single(matches);
        Assert.False(string.IsNullOrEmpty(matches[0].TaskId));
        Assert.False(string.IsNullOrEmpty(matches[0].AssigneeUsername));
        return matches[0];
    }

    private static async Task WithWorkflowInstance(Func<string, Task> action)
    {
        var created = await formDataApi.singleDataCreate(
            AppId,
            WorkflowEntryId,
            new Dictionary<string, object>(),
            new Dictionary<string, object> { { "is_start_workflow", true } });
        Assert.NotNull(created);
        string instanceId = created!.Value.GetProperty("data").GetProperty("_id").GetString() ?? "";
        Assert.False(string.IsNullOrEmpty(instanceId));

        try
        {
            await GetInstance(instanceId);
            await action(instanceId);
        }
        finally
        {
            var removeResp = await formDataApi.singleDataRemove(AppId, WorkflowEntryId, instanceId, new Dictionary<string, object>());
            Assert.NotNull(removeResp);
            Assert.Equal("success", removeResp!.Value.GetProperty("status").GetString());
        }
    }

    // 查询不改变流程状态，共用同一条新创建的测试实例
    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId，跳过 Queries", nameof(AppId), nameof(WorkflowEntryId))]
    public async Task Test01Queries()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            JsonElement instance = await GetInstance(instanceId);
            Console.WriteLine(instance);

            var comments = await workflowApi.approvalComments(AppId, WorkflowEntryId, instanceId, new Dictionary<string, object>());
            Assert.NotNull(comments);
            Console.WriteLine(comments);

            var logs = await workflowApi.instanceLogs(instanceId, new[] { "comment" }, new Dictionary<string, object>());
            Assert.NotNull(logs);
            Console.WriteLine(logs);

            var task = await GetRunningTask(instanceId, 1);
            var taskList = await workflowApi.taskList(task.AssigneeUsername, new Dictionary<string, object> { { "limit", 10 } });
            Assert.NotNull(taskList);
            Console.WriteLine(taskList);

            var ccList = await workflowApi.ccList(task.AssigneeUsername, new Dictionary<string, object> { { "limit", 10 } });
            Assert.NotNull(ccList);
            Console.WriteLine(ccList);
        });
    }

    // 每个修改状态的场景独立创建流程实例，不复用其他场景的 task_id
    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId，跳过 TaskApprove", nameof(AppId), nameof(WorkflowEntryId))]
    public async Task Test02TaskApprove()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            var task = await GetRunningTask(instanceId, 1);
            var res = await workflowApi.taskApprove(task.AssigneeUsername, instanceId, task.TaskId, CommentOption());
            Assert.NotNull(res);
            Assert.Equal("success", res!.Value.GetProperty("status").GetString());
            Console.WriteLine(res);
        });
    }

    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId / transferUsername，跳过 TaskTransfer", nameof(AppId), nameof(WorkflowEntryId), nameof(transferUsername))]
    public async Task Test03TaskTransfer()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            var task = await GetRunningTask(instanceId, 1);
            var res = await workflowApi.taskTransfer(task.AssigneeUsername, instanceId, task.TaskId, transferUsername, CommentOption());
            Assert.NotNull(res);
            Assert.Equal("success", res!.Value.GetProperty("status").GetString());
            Console.WriteLine(res);

            var current = await GetRunningTask(instanceId, 1);
            Assert.Equal(transferUsername, current.AssigneeUsername);
        });
    }

    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId / addSignUsernames，跳过 TaskAddSign", nameof(AppId), nameof(WorkflowEntryId), nameof(addSignUsernames))]
    public async Task Test04TaskAddSign()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            var task = await GetRunningTask(instanceId, 1);
            var res = await workflowApi.taskAddSign(task.AssigneeUsername, instanceId, task.TaskId, 0, addSignUsernames, CommentOption());
            Assert.NotNull(res);
            Assert.Equal("success", res!.Value.GetProperty("status").GetString());
            Console.WriteLine(res);
        });
    }

    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId，跳过 TaskReject", nameof(AppId), nameof(WorkflowEntryId))]
    public async Task Test05TaskReject()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            var task = await GetRunningTask(instanceId, 1);
            var res = await workflowApi.taskReject(instanceId, task.TaskId, task.AssigneeUsername, CommentOption());
            Assert.NotNull(res);
            Assert.Equal("success", res!.Value.GetProperty("status").GetString());
            Console.WriteLine(res);

            JsonElement instance = await GetInstance(instanceId);
            Assert.Equal(1, instance.GetProperty("status").GetInt32());
            Assert.Equal(0, instance.GetProperty("result").GetInt32());
        });
    }

    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId，跳过 TaskRollback", nameof(AppId), nameof(WorkflowEntryId))]
    public async Task Test06TaskRollback()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            var task = await GetRunningTask(instanceId, 1);
            var option = CommentOption();
            option["flow_id"] = 0;
            option["back_type"] = 1;

            var res = await workflowApi.taskRollback(task.AssigneeUsername, instanceId, task.TaskId, option);
            Assert.NotNull(res);
            Assert.Equal("success", res!.Value.GetProperty("status").GetString());
            Console.WriteLine(res);

            await GetRunningTask(instanceId, 0);
        });
    }

    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId 或未开启 enableRevoke，跳过 TaskRevoke", nameof(AppId), nameof(WorkflowEntryId), nameof(enableRevoke))]
    public async Task Test07TaskRevoke()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            await GetRunningTask(instanceId, 1);
            JsonElement instance = await GetInstance(instanceId);
            string creatorUsername = instance.GetProperty("creator").GetProperty("username").GetString() ?? "";
            Assert.False(string.IsNullOrEmpty(creatorUsername));

            var res = await workflowApi.taskRevoke(instanceId, creatorUsername, CommentOption());
            Assert.NotNull(res);
            Assert.Equal("success", res!.Value.GetProperty("status").GetString());
            Console.WriteLine(res);

            var task = await GetRunningTask(instanceId, 0);
            Assert.Equal(creatorUsername, task.AssigneeUsername);
        });
    }

    [RequiresConfigFact(typeof(WorkflowTest), "未配置 Global.AppId / Global.WorkflowEntryId，跳过 CloseThenActivate", nameof(AppId), nameof(WorkflowEntryId))]
    public async Task Test08CloseThenActivate()
    {
        await WithWorkflowInstance(async instanceId =>
        {
            var target = await GetRunningTask(instanceId, 1);

            var closeResp = await workflowApi.instanceClose(instanceId);
            Assert.NotNull(closeResp);
            Assert.Equal("success", closeResp!.Value.GetProperty("status").GetString());
            JsonElement closed = await GetInstance(instanceId);
            Assert.Equal(2, closed.GetProperty("status").GetInt32());

            var activateResp = await workflowApi.instanceActivate(instanceId, target.FlowId);
            Assert.NotNull(activateResp);
            Assert.Equal("success", activateResp!.Value.GetProperty("status").GetString());

            // 激活后重新获取有效待办，避免继续提交结束前的旧 task_id
            var activatedTask = await GetRunningTask(instanceId, target.FlowId);
            var approveResp = await workflowApi.taskApprove(activatedTask.AssigneeUsername, instanceId, activatedTask.TaskId, CommentOption());
            Assert.NotNull(approveResp);
            Assert.Equal("success", approveResp!.Value.GetProperty("status").GetString());
            Console.WriteLine(approveResp);
        });
    }
}
