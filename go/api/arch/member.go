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
	"fmt"
)

// MemberApiClient 成员Api
type MemberApiClient struct {
	*base.ApiClient
}

func (api *MemberApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
		"v2": true,
		"v5": true,
		"v6": true,
	}[version]
}

func (api *MemberApiClient) DefaultVersion() string {
	return "v6"
}

func (api *MemberApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *MemberApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// DeptMemberList 获取部门成员（递归）
func (api *MemberApiClient) DeptMemberList(deptNo int, options map[string]interface{}) (responseBody *model.MemberList, err error) {
	var path string
	api.checkVersion()
	version := api.Version

	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}

	switch api.Version {
	case "v1", "v2":
		path = fmt.Sprintf("department/%d/member_list", deptNo)
	case "v5", "v6":
		// v6降级为v5
		version = "v5"
		path = "corp/department/user/list"
		requestData["dept_no"] = deptNo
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

// UserInfo 获取成员
func (api *MemberApiClient) UserInfo(username string) (responseBody *model.MemberResponse, err error) {
	var path string
	var payload []byte
	api.checkVersion()

	switch api.Version {
	case "v1", "v2":
		path = fmt.Sprintf("user/%s/user_retrieve", username)
	case "v5", "v6":
		path = "corp/user/get"
		payload, err = json.Marshal(map[string]interface{}{
			"username": username,
		})
		if err != nil {
			return
		}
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

// UserCreate 创建成员
func (api *MemberApiClient) UserCreate(name string, options map[string]interface{}) (responseBody *model.MemberResponse, err error) {
	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}
	requestData["name"] = name
	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	var path string
	api.checkVersion()
	version := api.Version

	switch api.Version {
	case "v1", "v2":
		// v1 无创建成员接口，自动使用 v2
		version = "v2"
		path = "user/create"
	case "v5", "v6":
		path = "corp/user/create"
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

// UserUpdate 更新成员
func (api *MemberApiClient) UserUpdate(username string, options map[string]interface{}) (responseBody *model.MemberResponse, err error) {
	var path string
	api.checkVersion()
	version := api.Version

	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}

	switch api.Version {
	case "v1", "v2":
		// v1 无更新成员接口，自动使用 v2
		version = "v2"
		path = fmt.Sprintf("user/%s/update", username)
	case "v5", "v6":
		path = "corp/user/update"
		requestData["username"] = username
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

// UserDelete 删除成员
func (api *MemberApiClient) UserDelete(username string) (responseBody *model.Response, err error) {
	var path string
	var payload []byte
	api.checkVersion()
	version := api.Version

	switch api.Version {
	case "v1", "v2":
		// v1 无删除成员接口，自动使用 v2
		version = "v2"
		path = fmt.Sprintf("user/%s/delete", username)
	case "v5", "v6":
		path = "corp/user/delete"
		payload, err = json.Marshal(map[string]interface{}{
			"username": username,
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

// UserBatchDelete 批量删除成员
func (api *MemberApiClient) UserBatchDelete(usernames []string) (responseBody *model.Response, err error) {
	var path string
	api.checkVersion()
	version := api.Version

	switch api.Version {
	case "v1", "v2":
		// v1 无批量删除成员接口，自动使用 v2
		version = "v2"
		path = "user/batch_delete"
	case "v5", "v6":
		path = "corp/user/batch_delete"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"usernames": usernames,
	})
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

// UserImport 批量导入成员
func (api *MemberApiClient) UserImport(users []model.Member) (responseBody *model.Response, err error) {
	var path string
	api.checkVersion()
	version := api.Version

	switch api.Version {
	case "v1", "v2":
		// v1 无批量导入成员接口，自动使用 v2
		version = "v2"
		path = "user/import"
	case "v5", "v6":
		path = "corp/user/import"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"users": users,
	})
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

// UserFieldList 获取自定义字段列表
func (api *MemberApiClient) UserFieldList(options map[string]interface{}) (responseBody *model.UserFieldList, err error) {
	requestData := make(map[string]interface{}, len(options))
	for key, value := range options {
		requestData[key] = value
	}

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v6",
		Method:  "POST",
		Path:    "corp/user/field/list",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
