/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package model

// AuditLogTimeRange 审计日志查询时间范围（UTC，格式：yyyy-MM-dd'T'HH:mm:ss.SSS'Z'）
type AuditLogTimeRange struct {
	Start string `json:"start"`
	End   string `json:"end"`
}

// AuditLogDomain 审计日志领域定义
type AuditLogDomain struct {
	Domain     string   `json:"domain"`
	EventTypes []string `json:"event_types"`
}

// AuditLogDomains 审计日志类型定义响应
type AuditLogDomains struct {
	Domains []AuditLogDomain `json:"domains"`
}

// AuditLogTenant 审计日志租户信息
type AuditLogTenant struct {
	Id   string `json:"id,omitempty"`
	Name string `json:"name,omitempty"`
}

// AuditLogActorGeo 操作人地理位置
type AuditLogActorGeo struct {
	Country  string `json:"country,omitempty"`
	Province string `json:"province,omitempty"`
	City     string `json:"city,omitempty"`
}

// AuditLogActor 操作人信息
type AuditLogActor struct {
	Type      string            `json:"type,omitempty"`
	Id        string            `json:"id,omitempty"`
	Username  string            `json:"username,omitempty"`
	Name      string            `json:"name,omitempty"`
	Ip        string            `json:"ip,omitempty"`
	UserAgent string            `json:"user_agent,omitempty"`
	Geo       *AuditLogActorGeo `json:"geo,omitempty"`
}

// AuditLogEventMeta 审计事件元信息
type AuditLogEventMeta struct {
	Category string `json:"category,omitempty"`
	Action   string `json:"action,omitempty"`
	Outcome  string `json:"outcome,omitempty"`
	Severity string `json:"severity,omitempty"`
}

// AuditLogResource 审计日志关联资源
type AuditLogResource struct {
	Type       string `json:"type,omitempty"`
	Id         string `json:"id,omitempty"`
	Name       string `json:"name,omitempty"`
	ParentId   string `json:"parent_id,omitempty"`
	ParentType string `json:"parent_type,omitempty"`
}

// AuditLogItem 审计日志明细项
type AuditLogItem struct {
	EventId   string                 `json:"event_id"`
	EventTime string                 `json:"event_time"`
	EventType string                 `json:"event_type"`
	Domain    string                 `json:"domain"`
	Tenant    *AuditLogTenant        `json:"tenant,omitempty"`
	Actor     *AuditLogActor         `json:"actor,omitempty"`
	Event     *AuditLogEventMeta     `json:"event,omitempty"`
	Resource  *AuditLogResource      `json:"resource,omitempty"`
	Context   map[string]interface{} `json:"context,omitempty"`
	Detail    map[string]interface{} `json:"detail,omitempty"`
}

// AuditLogList 审计日志明细响应
type AuditLogList struct {
	HasMore bool           `json:"has_more"`
	Cursor  string         `json:"cursor,omitempty"`
	Items   []AuditLogItem `json:"items"`
}
