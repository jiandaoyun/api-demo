/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 * @author: Emma.czy
 * @date: 2026/12/22
 */

package platform

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"encoding/json"
)

// CorpUsageApiClient 资源用量Api
type CorpUsageApiClient struct {
	*base.ApiClient
}

func (api *CorpUsageApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
	}[version]
}

func (api *CorpUsageApiClient) DefaultVersion() string {
	return "v1"
}

func (api *CorpUsageApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *CorpUsageApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// UsageOverview 获取平台资源用量统计
func (api *CorpUsageApiClient) UsageOverview(options map[string]interface{}) (responseBody *model.CorpUsageOverview, err error) {
	requestData := make(map[string]interface{}, len(options))
	for key, value := range options {
		requestData[key] = value
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp_usage/overview",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// UsageAppMetrics 获取应用资源用量统计
func (api *CorpUsageApiClient) UsageAppMetrics(options map[string]interface{}) (responseBody *model.CorpUsageAppMetrics, err error) {
	requestData := make(map[string]interface{}, len(options))
	for key, value := range options {
		requestData[key] = value
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp_usage/app_metrics",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// UsageMemberMetrics 获取成员资源用量统计
func (api *CorpUsageApiClient) UsageMemberMetrics(options map[string]interface{}) (responseBody *model.CorpUsageMemberMetrics, err error) {
	requestData := make(map[string]interface{}, len(options))
	for key, value := range options {
		requestData[key] = value
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp_usage/member_metrics",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
