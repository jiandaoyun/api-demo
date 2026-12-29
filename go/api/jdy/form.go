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

// FormApiClient 表单Api
type FormApiClient struct {
	*base.ApiClient
}

func (api *FormApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
		"v2": true,
		"v5": true,
	}[version]
}

func (api *FormApiClient) DefaultVersion() string {
	return "v5"
}

func (api *FormApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *FormApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// FormWidgets 表单字段查询接口
func (api *FormApiClient) FormWidgets(appId, entryId string) (responseBody *model.FormWidgets, err error) {
	var path string
	var payload []byte

	api.checkVersion()
	switch api.Version {
	case "v1", "v2":
		path = fmt.Sprintf("app/%s/entry/%s/widgets", appId, entryId)
	case "v5":
		path = "app/entry/widget/list"
		// 参数app和entry_id放入body
		payload, err = json.Marshal(map[string]interface{}{
			"app_id":   appId,
			"entry_id": entryId,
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
