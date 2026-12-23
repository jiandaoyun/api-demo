/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package model

// UsageMetrics 资源用量指标
type UsageMetrics struct {
	App                   int   `json:"app"`
	FormCoop              int   `json:"form_coop"`
	FormWorkflow          int   `json:"form_workflow"`
	Dash                  int   `json:"dash"`
	Page                  int   `json:"page"`
	Etl                   int   `json:"etl"`
	Aggregate             int   `json:"aggregate"`
	PublicLink            int   `json:"public_link"`
	DataTrigger           int   `json:"data_trigger,omitempty"`
	Automation            int   `json:"automation"`
	Bpa                   int   `json:"bpa"`
	Data                  int64 `json:"data"`
	DailyAttachmentUpload int64 `json:"daily_attachment_upload"`
	DailyAutomationExec   int   `json:"daily_automation_exec"`
}

// UsageMember 资源用量关联成员信息
type UsageMember struct {
	MemberId string `json:"member_id"`
	Name     string `json:"name"`
}

// CorpUsageOverview 平台资源用量统计响应
type CorpUsageOverview struct {
	Date    string       `json:"date"`
	Metrics UsageMetrics `json:"metrics"`
}

// CorpUsageAppMetricItem 应用资源用量统计项
type CorpUsageAppMetricItem struct {
	AppId        string       `json:"app_id"`
	AppName      string       `json:"app_name"`
	GroupNo      int          `json:"group_no"`
	AppGroupName string       `json:"app_group_name"`
	Creator      *UsageMember `json:"creator,omitempty"`
	CreatedAt    string       `json:"created_at,omitempty"`
	LastEditAt   string       `json:"last_edit_at,omitempty"`
	LastVisitAt  string       `json:"last_visit_at,omitempty"`
	Metrics      UsageMetrics `json:"metrics"`
}

// CorpUsageAppMetrics 应用资源用量统计响应
type CorpUsageAppMetrics struct {
	Date    string                   `json:"date"`
	HasNext bool                     `json:"has_next"`
	Items   []CorpUsageAppMetricItem `json:"items"`
}

// CorpUsageMemberMetricItem 成员资源用量统计项
type CorpUsageMemberMetricItem struct {
	Member  *UsageMember `json:"member,omitempty"`
	Metrics UsageMetrics `json:"metrics"`
}

// CorpUsageMemberMetrics 成员资源用量统计响应
type CorpUsageMemberMetrics struct {
	Date    string                      `json:"date"`
	HasNext bool                        `json:"has_next"`
	Items   []CorpUsageMemberMetricItem `json:"items"`
}
