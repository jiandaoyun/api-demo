/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
 */

package jdy

import (
	"testing"

	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"

	"github.com/stretchr/testify/require"
)

// 真实接口测试示例：缺少应用、表单或对应操作的配置时会 SKIP。
// 建议配置测试专用流程：发起 -> 审批 -> 结束。
// 审批节点开启回退、转交、加签、否决的操作权限。
var workflowExampleConfig = struct {
	AppID            string
	EntryID          string
	TransferUsername string
	AddSignUsernames []string
	EnableRevoke     bool
}{
	AppID:            "",
	EntryID:          "",
	TransferUsername: "",
	AddSignUsernames: []string{""},
	EnableRevoke:     false, // 流程允许发起人撤回后，再显式开启。
}

type workflowExampleFixture struct {
	api        *WorkflowApiClient
	instanceID string
}

func TestWorkflowApi(t *testing.T) {
	cfg := workflowExampleConfig
	if cfg.AppID == "" || cfg.EntryID == "" {
		t.Skip("请配置 workflowExampleConfig 的 AppID、EntryID")
	}

	// 查询不改变流程状态，可以共用同一条测试数据。
	t.Run("Queries", func(t *testing.T) {
		f := newWorkflowExampleFixture(t)
		t.Run("InstanceGet", func(t *testing.T) {
			t.Log(base.JsonIndentString(f.instance(t)))
		})
		t.Run("ApprovalComments", func(t *testing.T) {
			res, err := f.api.ApprovalComments(cfg.AppID, cfg.EntryID, f.instanceID, map[string]interface{}{})
			require.NoError(t, err)
			require.NotNil(t, res)
			t.Log(base.JsonIndentString(res))
		})
		t.Run("InstanceLogs", func(t *testing.T) {
			res, err := f.api.InstanceLogs(f.instanceID, []string{"comment"}, map[string]interface{}{})
			require.NoError(t, err)
			require.NotNil(t, res)
			t.Log(base.JsonIndentString(res))
		})
	})

	// 每个修改状态的场景独立创建实例，不复用其他场景的 task_id。
	t.Run("TaskApprove", func(t *testing.T) {
		f := newWorkflowExampleFixture(t)
		f.approve(t, f.runningTask(t, 1))
	})

	t.Run("TaskTransfer", func(t *testing.T) {
		if cfg.TransferUsername == "" {
			t.Skip("未配置 TransferUsername")
		}
		f := newWorkflowExampleFixture(t)
		task := f.runningTask(t, 1)
		res, err := f.api.TaskTransfer(task.Assignee.Username, f.instanceID, task.TaskId,
			cfg.TransferUsername, workflowExampleComment())
		requireWorkflowExampleSuccess(t, res, err)
		// 转交后重新查询，确认待办已交给配置的测试成员。
		current := f.runningTask(t, 1)
		require.Equal(t, cfg.TransferUsername, current.Assignee.Username)
	})

	t.Run("TaskAddSign", func(t *testing.T) {
		if len(cfg.AddSignUsernames) == 0 {
			t.Skip("未配置 AddSignUsernames")
		}
		f := newWorkflowExampleFixture(t)
		task := f.runningTask(t, 1)
		res, err := f.api.TaskAddSign(task.Assignee.Username, f.instanceID, task.TaskId,
			0, cfg.AddSignUsernames, workflowExampleComment())
		requireWorkflowExampleSuccess(t, res, err)
	})

	t.Run("TaskReject", func(t *testing.T) {
		f := newWorkflowExampleFixture(t)
		task := f.runningTask(t, 1)
		res, err := f.api.TaskReject(f.instanceID, task.TaskId, task.Assignee.Username, workflowExampleComment())
		requireWorkflowExampleSuccess(t, res, err)
		instance := f.instance(t)
		require.Equal(t, 1, instance.Status, "否决后流程应结束")
		require.Equal(t, 0, instance.Result, "审批结果应为否决")
	})

	t.Run("TaskRollback", func(t *testing.T) {
		f := newWorkflowExampleFixture(t)
		// 审批还未提交时，直接回退到发起节点；提交会使单节点流程结束。
		task := f.runningTask(t, 1)
		option := workflowExampleComment()
		option["flow_id"] = 0
		option["back_type"] = 1 // 回退后正常流转，也支持节点要求回退人选择的情况。
		res, err := f.api.TaskRollback(task.Assignee.Username, f.instanceID, task.TaskId, option)
		requireWorkflowExampleSuccess(t, res, err)
		f.runningTask(t, 0)
	})

	t.Run("TaskRevoke", func(t *testing.T) {
		if !cfg.EnableRevoke {
			t.Skip("未开启 EnableRevoke；请先确认流程允许发起人撤回")
		}
		f := newWorkflowExampleFixture(t)
		f.runningTask(t, 1)
		creatorUsername := f.instance(t).Creator.Username
		require.NotEmpty(t, creatorUsername, "发起人撤回需要有效的创建者 username")
		// 审批未处理时由发起人撤回；不传 task_id 表示撤回发起节点。
		res, err := f.api.TaskRevoke(f.instanceID, creatorUsername, workflowExampleComment())
		requireWorkflowExampleSuccess(t, res, err)
		task := f.runningTask(t, 0)
		require.Equal(t, creatorUsername, task.Assignee.Username, "撤回后待办应回到发起人")
	})

	t.Run("CloseThenActivate", func(t *testing.T) {
		f := newWorkflowExampleFixture(t)
		target := f.runningTask(t, 1)
		res, err := f.api.InstanceClose(f.instanceID)
		requireWorkflowExampleSuccess(t, res, err)
		require.Equal(t, 2, f.instance(t).Status, "结束后应为手动结束状态")
		res, err = f.api.InstanceActivate(f.instanceID, target.FlowId)
		requireWorkflowExampleSuccess(t, res, err)
		// 激活后重新取待办，避免继续提交结束前的旧 task_id。
		f.approve(t, f.runningTask(t, target.FlowId))
	})
}

func newWorkflowExampleFixture(t *testing.T) *workflowExampleFixture {
	t.Helper()
	cfg := workflowExampleConfig
	formAPI := &FormDataApiClient{ApiClient: &base.ApiClient{
		Host: base.Host, ApiKey: base.ApiKey,
	}}
	created, err := formAPI.SingleDataCreate(cfg.AppID, cfg.EntryID, map[string]interface{}{},
		map[string]interface{}{"is_start_workflow": true})
	require.NoError(t, err)
	require.NotNil(t, created)
	instanceID, ok := created.Data["_id"].(string)
	require.True(t, ok, "创建响应缺少字符串类型的 _id")
	require.NotEmpty(t, instanceID)

	// 在后续断言之前注册清理，失败或跳过时也会删除本次创建的数据。
	t.Cleanup(func() {
		res, err := formAPI.SingleDataRemove(cfg.AppID, cfg.EntryID, instanceID, map[string]interface{}{})
		if err != nil {
			t.Errorf("清理实例 %s 失败：%v", instanceID, err)
			return
		}
		if res == nil || res.Status != "success" {
			t.Errorf("清理实例 %s 失败：%s", instanceID, base.JsonIndentString(res))
		}
	})

	f := &workflowExampleFixture{
		api: &WorkflowApiClient{ApiClient: &base.ApiClient{
			Host: base.Host, ApiKey: base.ApiKey,
		}},
		instanceID: instanceID,
	}
	f.instance(t) // 确认实例属于配置的测试应用和表单。
	return f
}

func (f *workflowExampleFixture) instance(t *testing.T) *model.Instance {
	t.Helper()
	res, err := f.api.InstanceGet(f.instanceID, map[string]interface{}{"tasks_type": 1})
	require.NoError(t, err)
	require.NotNil(t, res)
	require.Equal(t, f.instanceID, res.InstanceId)
	require.Equal(t, workflowExampleConfig.AppID, res.AppId)
	require.Equal(t, workflowExampleConfig.EntryID, res.FormId)
	return res
}

func (f *workflowExampleFixture) runningTask(t *testing.T, flowID int) model.Task {
	t.Helper()
	instance := f.instance(t)
	require.Equal(t, 0, instance.Status, "流程必须处于运行状态")
	var matches []model.Task
	for _, task := range instance.Tasks {
		if task.Status == 0 && task.FlowId == flowID {
			matches = append(matches, task)
		}
	}
	// 示例要求每个节点只有一个负责人；多人会签需增加负责人筛选配置。
	require.Len(t, matches, 1, "节点 %d 应有且仅有一个进行中的待办，请检查流程配置", flowID)
	task := matches[0]
	require.Equal(t, f.instanceID, task.InstanceId)
	require.Equal(t, workflowExampleConfig.AppID, task.AppId)
	require.Equal(t, workflowExampleConfig.EntryID, task.FormId)
	require.NotEmpty(t, task.TaskId)
	require.NotEmpty(t, task.Assignee.Username)
	return task
}

func (f *workflowExampleFixture) approve(t *testing.T, task model.Task) {
	t.Helper()
	res, err := f.api.TaskApprove(task.Assignee.Username, f.instanceID, task.TaskId, workflowExampleComment())
	requireWorkflowExampleSuccess(t, res, err)
}

func workflowExampleComment() map[string]interface{} {
	// 每次返回新 map，避免客户端补充参数后污染下一次请求。
	return map[string]interface{}{"comment": "workflow 接口集成测试"}
}

func requireWorkflowExampleSuccess(t *testing.T, res *model.Response, err error) {
	t.Helper()
	require.NoError(t, err)
	require.NotNil(t, res)
	require.Equal(t, "success", res.Status, "业务调用失败：code=%d, message=%s", res.Code, res.Message)
	t.Log(base.JsonIndentString(res))
}
