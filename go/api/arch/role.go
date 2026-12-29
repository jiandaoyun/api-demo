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

// RoleApiClient 角色Api
type RoleApiClient struct {
	*base.ApiClient
}

func (api *RoleApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v2": true,
		"v5": true,
	}[version]
}

func (api *RoleApiClient) DefaultVersion() string {
	return "v5"
}

func (api *RoleApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *RoleApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// RoleList 角色列表
func (api *RoleApiClient) RoleList(options map[string]interface{}) (responseBody *model.RoleList, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/list"
	case "v5":
		path = "corp/role/list"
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

// RoleCreate 角色创建
func (api *RoleApiClient) RoleCreate(name string, groupNo int) (responseBody *model.RoleResponse, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/create"
	case "v5":
		path = "corp/role/create"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"name":     name,
		"group_no": groupNo,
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

// RoleUpdate 角色更新
func (api *RoleApiClient) RoleUpdate(roleNo, groupNo int, option map[string]interface{}) (responseBody *model.RoleResponse, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/update"
	case "v5":
		path = "corp/role/update"
	}

	requestData := make(map[string]interface{}, len(option)+2)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["role_no"] = roleNo
	requestData["group_no"] = groupNo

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

// RoleDelete 角色删除
func (api *RoleApiClient) RoleDelete(roleNo int) (responseBody map[string]interface{}, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/delete"
	case "v5":
		path = "corp/role/delete"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"role_no": roleNo,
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

// RoleMemberList 列出角色下所有成员
func (api *RoleApiClient) RoleMemberList(roleNo int, option map[string]interface{}) (responseBody *model.MemberList, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/member_list"
	case "v5":
		path = "corp/role/user/list"
	}

	requestData := make(map[string]interface{}, len(option)+1)
	for key, value := range option {
		requestData[key] = value
	}
	requestData["role_no"] = roleNo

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

// RoleAddMembers 为自建角色批量添加成员
func (api *RoleApiClient) RoleAddMembers(roleNo int, usernames []string) (responseBody *model.Response, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/add_members"
	case "v5":
		path = "corp/role/add_members"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"role_no":   roleNo,
		"usernames": usernames,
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

// RoleRemoveMembers 为自建角色批量移除成员
func (api *RoleApiClient) RoleRemoveMembers(roleNo int, usernames []string) (responseBody *model.Response, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "role/remove_members"
	case "v5":
		path = "corp/role/remove_members"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"role_no":   roleNo,
		"usernames": usernames,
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
