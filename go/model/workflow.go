/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
 */

package model

import "time"

type ApprovalComment struct {
	Operator     Member `json:"operator"`
	FlowAction   string `json:"flowAction"`
	Comment      string `json:"comment"`
	FlowNodeName string `json:"flowNodeName"`
	SignatureURL string `json:"signature_url"`
}

type ApprovalCommentList struct {
	ApproveCommentList []ApprovalComment `json:"approveCommentList"`
}

type Task struct {
	AppId        string `json:"app_id"`
	FormId       string `json:"form_id"`
	FormTitle    string `json:"form_title"`
	Title        string `json:"title"`
	InstanceId   string `json:"instance_id"`
	TaskId       string `json:"task_id"`
	FlowId       int    `json:"flow_id"`
	FlowName     string `json:"flow_name"`
	Url          string `json:"url"`
	Assignee     Member `json:"assignee"`
	Creator      Member `json:"creator"`
	CreateTime   string `json:"create_time"`
	CreateAction string `json:"create_action"`
	FinishTime   string `json:"finish_time"`
	FinishAction string `json:"finish_action"`
	Status       int    `json:"status"`
}

type TaskList struct {
	HasMore bool   `json:"has_more"`
	Tasks   []Task `json:"tasks"`
}

type Instance struct {
	AppId      string `json:"app_id"`
	FormId     string `json:"form_id"`
	FormTitle  string `json:"form_title"`
	InstanceId string `json:"instance_id"`
	Url        string `json:"url"`
	UpdateTime string `json:"update_time"`
	CreateTime string `json:"create_time"`
	FinishTime string `json:"finish_time"`
	Creator    Member `json:"creator"`
	Status     int    `json:"status"`
	Result     int    `json:"result"`
	Tasks      []Task `json:"tasks"`
}

type LogAttachment struct {
	Name string `json:"name"`
	Size int    `json:"size"`
	Mime string `json:"mime"`
	Url  string `json:"url"`
}

type LogSignature struct {
	Url string `json:"url"`
}

type InstanceLog struct {
	FlowId       int             `json:"flow_id"`
	FlowName     string          `json:"flow_name"`
	CreateAction string          `json:"create_action"`
	CreateTime   *time.Time      `json:"create_time"`
	FinishAction string          `json:"finish_action"`
	FinishTime   *time.Time      `json:"finish_time"`
	Comment      string          `json:"comment"`
	Signature    LogSignature    `json:"signature"`
	Attachments  []LogAttachment `json:"attachments"`
	Operator     Member          `json:"operator"`
}

type InstanceLogList struct {
	Logs []InstanceLog `json:"logs"`
}

type CC struct {
	AppId       string     `json:"app_id"`
	FormId      string     `json:"form_id"`
	TaskId      string     `json:"task_id"`
	FormTitle   string     `json:"form_title"`
	Title       string     `json:"title"`
	FlowId      int        `json:"flow_id"`
	FlowName    string     `json:"flow_name"`
	InstanceId  string     `json:"instance_id"`
	Url         string     `json:"url"`
	Assignee    Member     `json:"assignee"`
	Creator     Member     `json:"creator"`
	CreateTime  *time.Time `json:"create_time"`
	FinishTime  *time.Time `json:"finish_time"`
	Status      int        `json:"status"`
	StartTime   *time.Time `json:"start_time"`
	StartAction string     `json:"start_action"`
}

type CCList struct {
	HasMore bool `json:"has_more"`
	CCList  []CC `json:"cc_list"`
}
