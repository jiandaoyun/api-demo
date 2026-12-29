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

// FormDataApiClient 表单数据Api
type FormDataApiClient struct {
	*base.ApiClient
}

func (api *FormDataApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
		"v2": true,
		"v3": true,
		"v4": true,
		"v5": true,
	}[version]
}

func (api *FormDataApiClient) DefaultVersion() string {
	return "v5"
}

func (api *FormDataApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *FormDataApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// SingleDataCreate 新建单条数据接口
func (api *FormDataApiClient) SingleDataCreate(appId, entryId string, data, option map[string]interface{}) (responseBody *model.FormData, err error) {
	var path string

	requestData := make(map[string]interface{}, len(option)+3)
	for key, value := range option {
		requestData[key] = value
	}

	api.checkVersion()
	switch api.Version {
	case "v1", "v2", "v3", "v4":
		path = fmt.Sprintf("app/%s/entry/%s/data_create", appId, entryId)
	case "v5":
		path = "app/entry/data/create"
		// 参数app_id和entry_id放入body
		requestData["app_id"] = appId
		requestData["entry_id"] = entryId
	}

	requestData["data"] = data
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

// SingleDataQuery 查询单条数据接口
func (api *FormDataApiClient) SingleDataQuery(appId, entryId, dataId string) (responseBody *model.FormData, err error) {
	var path string
	var payload []byte

	api.checkVersion()
	version := api.Version
	switch api.Version {
	case "v1", "v2", "v3", "v4":
		// 没有v3，默认降级为v2
		if version == "v3" {
			version = "v2"
		}

		path = fmt.Sprintf("app/%s/entry/%s/data_retrieve", appId, entryId)
		payload, err = json.Marshal(map[string]interface{}{
			"data_id": dataId,
		})
		if err != nil {
			return
		}
	case "v5":
		path = "app/entry/data/get"
		payload, err = json.Marshal(map[string]interface{}{
			"data_id": dataId,
			// 参数app和entry_id放入body
			"app_id":   appId,
			"entry_id": entryId,
		})
		if err != nil {
			return
		}
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: version,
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

// SingleDataUpdate 修改单条数据接口
func (api *FormDataApiClient) SingleDataUpdate(appId, entryId, dataId string, data, option map[string]interface{}) (responseBody *model.FormData, err error) {
	var path string

	requestData := make(map[string]interface{}, len(option)+4)
	for key, value := range option {
		requestData[key] = value
	}

	api.checkVersion()
	switch api.Version {
	case "v1", "v2", "v3", "v4":
		path = fmt.Sprintf("app/%s/entry/%s/data_update", appId, entryId)
	case "v5":
		path = "app/entry/data/update"
		// 参数app_id和entry_id放入body
		requestData["app_id"] = appId
		requestData["entry_id"] = entryId
	}

	requestData["data"] = data
	requestData["data_id"] = dataId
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

// SingleDataRemove 删除单条数据接口
func (api *FormDataApiClient) SingleDataRemove(appId, entryId, dataId string, option map[string]interface{}) (responseBody *model.Response, err error) {
	var path, version string

	requestData := make(map[string]interface{}, len(option)+3)
	for key, value := range option {
		requestData[key] = value
	}

	api.checkVersion()
	switch api.Version {
	case "v5":
		version = "v5"
		path = "app/entry/data/delete"
		// 参数app_id和entry_id放入body
		requestData["app_id"] = appId
		requestData["entry_id"] = entryId
	default:
		version = "v1"
		path = fmt.Sprintf("app/%s/entry/%s/data_delete", appId, entryId)
	}

	requestData["data_id"] = dataId
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: version,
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

// BatchDataCreate 新建多条数据接口
func (api *FormDataApiClient) BatchDataCreate(appId, entryId string, dataList []map[string]interface{}, option map[string]interface{}) (responseBody *model.BatchResponse, err error) {
	var path, version string

	requestData := make(map[string]interface{}, len(option)+3)
	for key, value := range option {
		requestData[key] = value
	}

	api.checkVersion()
	switch api.Version {
	case "v5":
		version = "v5"
		path = "app/entry/data/batch_create"
		// 参数app_id和entry_id放入body
		requestData["app_id"] = appId
		requestData["entry_id"] = entryId
	default:
		version = "v1"
		path = fmt.Sprintf("app/%s/entry/%s/data_batch_create", appId, entryId)
	}

	requestData["data_list"] = dataList
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: version,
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

// BatchDataQuery 查询多条数据接口
func (api *FormDataApiClient) BatchDataQuery(appId, entryId string, option map[string]interface{}) (responseBody *model.FormDataList, err error) {
	var path string

	requestData := make(map[string]interface{}, len(option)+2)
	for key, value := range option {
		requestData[key] = value
	}

	api.checkVersion()
	version := api.Version
	switch api.Version {
	case "v1", "v2", "v3", "v4":
		// 没有v3，默认降级为v2
		if version == "v3" {
			version = "v2"
		}

		path = fmt.Sprintf("app/%s/entry/%s/data", appId, entryId)
	case "v5":
		path = "app/entry/data/list"
		// 参数app_id和entry_id放入body
		requestData["app_id"] = appId
		requestData["entry_id"] = entryId
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: version,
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

// BatchDataUpdate 修改多条数据接口
func (api *FormDataApiClient) BatchDataUpdate(appId, entryId string, dataIds []string, data map[string]interface{}, option map[string]interface{}) (responseBody *model.BatchResponse, err error) {
	var path, version string

	requestData := make(map[string]interface{}, len(option)+4)
	for key, value := range option {
		requestData[key] = value
	}

	api.checkVersion()
	switch api.Version {
	case "v5":
		version = "v5"
		path = "app/entry/data/batch_update"
		// 参数app_id和entry_id放入body
		requestData["app_id"] = appId
		requestData["entry_id"] = entryId
	default:
		version = "v1"
		path = fmt.Sprintf("app/%s/entry/%s/data_batch_update", appId, entryId)
	}

	requestData["data_ids"] = dataIds
	requestData["data"] = data
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: version,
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

// BatchDataRemove 删除多条数据接口
func (api *FormDataApiClient) BatchDataRemove(appId, entryId string, dataIds []string) (responseBody *model.BatchResponse, err error) {
	var path, version string
	var payload []byte

	api.checkVersion()
	switch api.Version {
	case "v5":
		version = "v5"
		path = "app/entry/data/batch_delete"
		payload, err = json.Marshal(map[string]interface{}{
			"data_ids": dataIds,
			// 参数app_id和entry_id放入body
			"app_id":   appId,
			"entry_id": entryId,
		})
		if err != nil {
			return
		}
	default:
		version = "v1"
		path = fmt.Sprintf("app/%s/entry/%s/data_batch_delete", appId, entryId)
		payload, err = json.Marshal(map[string]interface{}{
			"data_ids": dataIds,
		})
		if err != nil {
			return
		}
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: version,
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

// BatchDataHardRemove 硬删除多条数据接口
func (api *FormDataApiClient) BatchDataHardRemove(appId, entryId string, dataIds []string) (responseBody *model.BatchResponse, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"app_id":   appId,
		"entry_id": entryId,
		"data_ids": dataIds,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v5",
		Method:  "POST",
		Path:    "app/entry/data/batch_hard_delete",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
