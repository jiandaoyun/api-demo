/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/5/17
 */

package jdy

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"encoding/json"
	"fmt"
)

// AppApiClient 应用Api
type AppApiClient struct {
	*base.ApiClient
}

func (api *AppApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
		"v5": true,
	}[version]
}

func (api *AppApiClient) DefaultVersion() string {
	return "v5"
}

func (api *AppApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *AppApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// AppList 应用列表
func (api *AppApiClient) AppList(option map[string]interface{}) (responseBody *model.AppList, err error) {
	requestData := make(map[string]interface{}, len(option))
	for key, value := range option {
		requestData[key] = value
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	api.checkVersion()
	var path string
	switch api.Version {
	case "v1":
		path = "app/retrieve_all"
	case "v5":
		path = "app/list"
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    path,
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// EntryList 表单列表
func (api *AppApiClient) EntryList(appId string, option map[string]interface{}) (responseBody *model.EntryList, err error) {
	api.checkVersion()
	var path string

	requestData := make(map[string]interface{}, len(option)+1)
	for key, value := range option {
		requestData[key] = value
	}

	switch api.Version {
	case "v1":
		path = fmt.Sprintf("app/%s/entry_retrieve", appId)
	case "v5":
		path = "app/entry/list"
		// 参数app_id放入body
		requestData["app_id"] = appId
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    path,
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
