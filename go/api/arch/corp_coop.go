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

// CorpCoopApiClient 企业互联Api
type CorpCoopApiClient struct {
	*base.ApiClient
}

func (api *CorpCoopApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v4": true,
		"v5": true,
	}[version]
}

func (api *CorpCoopApiClient) DefaultVersion() string {
	return "v5"
}

func (api *CorpCoopApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *CorpCoopApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// CorpCoopDepartList 列出我连接的企业
func (api *CorpCoopApiClient) CorpCoopDepartList(options map[string]interface{}) (responseBody *model.CorpCoopDeptList, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v4":
		path = "corp_coop/guest/department_list"
	case "v5":
		path = "corp/guest/department/list"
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

// CorpCoopMemberList 列出我连接的企业对接人
func (api *CorpCoopApiClient) CorpCoopMemberList(options map[string]interface{}) (responseBody *model.CorpCoopMemberList, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v4":
		path = "corp_coop/guest/member_list"
	case "v5":
		path = "corp/guest/user/list"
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

// CorpCoopUserInfo 列出我连接的企业对接人详细信息
func (api *CorpCoopApiClient) CorpCoopUserInfo(username string) (responseBody *model.CorpCoopMemberResponse, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v4":
		path = "corp_coop/guest/user_retrieve"
	case "v5":
		path = "corp/guest/user/get"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"username": username,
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
