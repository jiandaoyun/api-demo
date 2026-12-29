/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"encoding/json"
)

// ExternalMemberApiClient 外部用户Api
type ExternalMemberApiClient struct {
	*base.ApiClient
}

func (api *ExternalMemberApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v6": true,
	}[version]
}

func (api *ExternalMemberApiClient) DefaultVersion() string {
	return "v6"
}

func (api *ExternalMemberApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *ExternalMemberApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// UserInfo 获取外部用户信息
func (api *ExternalMemberApiClient) UserInfo(username string) (responseBody *model.ExternalMemberResponse, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"username": username,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp/external/user/get",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// UserUpdate 修改外部用户
func (api *ExternalMemberApiClient) UserUpdate(username string, options map[string]interface{}) (responseBody *model.ExternalMemberResponse, err error) {
	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}
	requestData["username"] = username

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp/external/user/update",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// UserDelete 删除外部用户
func (api *ExternalMemberApiClient) UserDelete(username string) (responseBody *model.Response, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"username": username,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp/external/user/delete",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// UserBatchDelete 批量删除外部用户
func (api *ExternalMemberApiClient) UserBatchDelete(usernames []string) (responseBody *model.Response, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"usernames": usernames,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    "corp/external/user/batch_delete",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
