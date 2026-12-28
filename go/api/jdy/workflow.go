/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/5/17
 */

package jdy

import (
	"encoding/json"
	"fmt"
	"net/http"
	"strings"

	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
)

// WorkflowApiClient 流程Api
type WorkflowApiClient struct {
	*base.ApiClient
}

func (api *WorkflowApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
	}[version]
}

func (api *WorkflowApiClient) DefaultVersion() string {
	return "v1"
}

// DoRequest 发送http请求
func (api *WorkflowApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
	return api.ApiClient.DoRequest(option)
}

// ApprovalComments 获取单条表单流程数据的审批意见
func (api *WorkflowApiClient) ApprovalComments(appId, entryId, dataId string, option map[string]interface{}) (responseBody *model.ApprovalCommentList, err error) {
	requestData := make(map[string]interface{}, len(option))
	for key, value := range option {
		requestData[key] = value
	}
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    fmt.Sprintf("app/%s/entry/%s/data/%s/approval_comments", appId, entryId, dataId),
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// InstanceGet 查询流程实例信息
func (api *WorkflowApiClient) InstanceGet(instanceId string, option map[string]interface{}) (responseBody *model.Instance, err error) {
	requestData := make(map[string]interface{}, len(option)+1)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["instance_id"] = instanceId
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v6",
		Method:  "POST",
		Path:    "workflow/instance/get",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// InstanceLogs 查询流程日志
func (api *WorkflowApiClient) InstanceLogs(instanceId string, types []string, option map[string]interface{}) (responseBody *model.InstanceLogList, err error) {
	requestData := make(map[string]interface{}, len(option)+2)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["instance_id"] = instanceId
	requestData["types"] = types
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/instance/logs",
		Payload: payload,
	})
	if err != nil {
		return
	}

	// 该接口查询失败时服务端会以 HTTP 200 返回 {"status": false, "code": ..., "message": ...}
	var errResp struct {
		Status  *bool           `json:"status"`
		Code    json.RawMessage `json:"code"`
		Message string          `json:"message"`
		Msg     string          `json:"msg"`
	}
	if json.Unmarshal(response, &errResp) == nil && errResp.Status != nil && !*errResp.Status {
		var code int
		if len(errResp.Code) > 0 {
			_ = json.Unmarshal(errResp.Code, &code)
		}
		message := strings.TrimSpace(errResp.Message)
		if message == "" {
			message = strings.TrimSpace(errResp.Msg)
		}
		err = &base.APIError{
			StatusCode: http.StatusOK,
			Code:       code,
			Message:    message,
		}
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// InstanceClose 结束流程实例
func (api *WorkflowApiClient) InstanceClose(instanceId string) (responseBody *model.Response, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"instance_id": instanceId,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/instance/close",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// InstanceActivate 激活流程实例
func (api *WorkflowApiClient) InstanceActivate(instanceId string, flowId int) (responseBody *model.Response, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"instance_id": instanceId,
		"flow_id":     flowId,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/instance/activate",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskList 查询我的待办
func (api *WorkflowApiClient) TaskList(username string, option map[string]interface{}) (responseBody *model.TaskList, err error) {
	requestData := make(map[string]interface{}, len(option)+1)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["username"] = username
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v6",
		Method:  "POST",
		Path:    "workflow/task/list",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskApprove 流程待办提交
func (api *WorkflowApiClient) TaskApprove(username, instanceId, taskId string, option map[string]interface{}) (responseBody *model.Response, err error) {
	requestData := make(map[string]interface{}, len(option)+3)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["username"] = username
	requestData["instance_id"] = instanceId
	requestData["task_id"] = taskId

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/task/approve",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskRollback 流程待办回退
func (api *WorkflowApiClient) TaskRollback(username, instanceId, taskId string, option map[string]interface{}) (responseBody *model.Response, err error) {
	requestData := make(map[string]interface{}, len(option)+3)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["username"] = username
	requestData["instance_id"] = instanceId
	requestData["task_id"] = taskId

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v2",
		Method:  "POST",
		Path:    "workflow/task/rollback",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskTransfer 流程待办转交
func (api *WorkflowApiClient) TaskTransfer(username, instanceId, taskId, transferUsername string, option map[string]interface{}) (responseBody *model.Response, err error) {
	requestData := make(map[string]interface{}, len(option)+4)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["username"] = username
	requestData["instance_id"] = instanceId
	requestData["task_id"] = taskId
	requestData["transfer_username"] = transferUsername

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/task/transfer",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskAddSign 流程待办加签
func (api *WorkflowApiClient) TaskAddSign(username, instanceId, taskId string, addSignType int, addSignUsernames []string, option map[string]interface{}) (responseBody *model.Response, err error) {
	requestData := make(map[string]interface{}, len(option)+5)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["username"] = username
	requestData["instance_id"] = instanceId
	requestData["task_id"] = taskId
	requestData["add_sign_type"] = addSignType
	requestData["add_sign_usernames"] = addSignUsernames

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v2",
		Method:  "POST",
		Path:    "workflow/task/add_sign",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskRevoke 流程待办撤回
func (api *WorkflowApiClient) TaskRevoke(instanceId, username string, option map[string]interface{}) (responseBody *model.Response, err error) {
	requestData := make(map[string]interface{}, len(option)+2)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["instance_id"] = instanceId
	requestData["username"] = username

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v2",
		Method:  "POST",
		Path:    "workflow/task/revoke",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// TaskReject 流程待办否决
func (api *WorkflowApiClient) TaskReject(instanceId, taskId, username string, option map[string]interface{}) (responseBody *model.Response, err error) {
	requestData := make(map[string]interface{}, len(option)+3)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["instance_id"] = instanceId
	requestData["task_id"] = taskId
	requestData["username"] = username

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/task/reject",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// CCList 查询抄送列表
func (api *WorkflowApiClient) CCList(username string, option map[string]interface{}) (responseBody *model.CCList, err error) {
	requestData := make(map[string]interface{}, len(option)+1)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["username"] = username
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "workflow/cc/list",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
