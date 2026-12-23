/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/13
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"encoding/json"
)

// RoleGroupApiClient 角色组Api
type RoleGroupApiClient struct {
	*base.ApiClient
}

func (api *RoleGroupApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v2": true,
		"v5": true,
	}[version]
}

func (api *RoleGroupApiClient) DefaultVersion() string {
	return "v5"
}

func (api *RoleGroupApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *RoleGroupApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// RoleGroupList 角色组列表
func (api *RoleGroupApiClient) RoleGroupList(options map[string]interface{}) (responseBody *model.RoleGroupList, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role_group/list"
	case "v5":
		path = "corp/role_group/list"
	}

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
		Path:    path,
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// RoleGroupCreate 创建角色组
func (api *RoleGroupApiClient) RoleGroupCreate(name string) (responseBody *model.RoleGroupResponse, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role_group/create"
	case "v5":
		path = "corp/role_group/create"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"name": name,
	})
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

// RoleGroupUpdate 更新角色组
func (api *RoleGroupApiClient) RoleGroupUpdate(roleGroupNo int, name string) (responseBody *model.RoleGroupResponse, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role_group/update"
	case "v5":
		path = "corp/role_group/update"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"role_group_no": roleGroupNo,
		"name":          name,
	})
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

// RoleGroupDelete 删除自建角色组
func (api *RoleGroupApiClient) RoleGroupDelete(roleGroupNo int) (responseBody *model.Response, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role_group/delete"
	case "v5":
		path = "corp/role_group/delete"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"role_group_no": roleGroupNo,
	})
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

	if len(response) == 0 {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
