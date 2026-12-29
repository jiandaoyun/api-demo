/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package platform

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"encoding/json"
)

// AuditLogApiClient 审计日志Api
type AuditLogApiClient struct {
	*base.ApiClient
}

func (api *AuditLogApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
	}[version]
}

func (api *AuditLogApiClient) DefaultVersion() string {
	return "v1"
}

func (api *AuditLogApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *AuditLogApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// AuditLogDomains 获取审计日志类型定义
func (api *AuditLogApiClient) AuditLogDomains() (responseBody *model.AuditLogDomains, err error) {
	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "audit_log/domains",
		Payload: []byte("{}"),
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// AuditLogList 获取审计日志明细
func (api *AuditLogApiClient) AuditLogList(domain string, timeRange model.AuditLogTimeRange, options map[string]interface{}) (responseBody *model.AuditLogList, err error) {
	requestData := make(map[string]interface{}, len(options)+2)
	for key, value := range options {
		requestData[key] = value
	}
	requestData["domain"] = domain
	requestData["time_range"] = timeRange

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "audit_log/list",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
