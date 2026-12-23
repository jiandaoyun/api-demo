/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/5/17
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"encoding/json"
	"fmt"
)

// DeptApiClient 部门Api
type DeptApiClient struct {
	*base.ApiClient
}

func (api *DeptApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v2": true,
		"v5": true,
		"v6": true,
	}[version]
}

func (api *DeptApiClient) DefaultVersion() string {
	return "v6"
}

func (api *DeptApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *DeptApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// DeptList （递归）获取部门列表
func (api *DeptApiClient) DeptList(deptNo int, options map[string]interface{}) (responseBody *model.DeptList, err error) {
	var path string
	api.checkVersion()

	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}

	switch api.Version {
	case "v2":
		path = fmt.Sprintf("department/%d/department_list", deptNo)
	case "v5", "v6":
		path = "corp/department/list"
		requestData["dept_no"] = deptNo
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

// DeptCreate 创建部门
func (api *DeptApiClient) DeptCreate(name string, options map[string]interface{}) (responseBody *model.DeptResponse, err error) {
	var path string
	api.checkVersion()

	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}
	requestData["name"] = name

	payload, err := json.Marshal(requestData)
	if err != nil {
		return
	}

	switch api.Version {
	case "v2":
		path = "department/create"
	case "v5", "v6":
		path = "corp/department/create"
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

// DeptUpdate 更新部门
func (api *DeptApiClient) DeptUpdate(deptNo int, options map[string]interface{}) (responseBody *model.DeptResponse, err error) {
	var path string
	api.checkVersion()

	requestData := make(map[string]interface{}, len(options)+1)
	for key, value := range options {
		requestData[key] = value
	}

	switch api.Version {
	case "v2":
		path = fmt.Sprintf("department/%d/update", deptNo)
	case "v5", "v6":
		path = "corp/department/update"
		requestData["dept_no"] = deptNo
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

// DeptDelete 删除部门
func (api *DeptApiClient) DeptDelete(deptNo int) (responseBody *model.Response, err error) {
	var path string
	var payload []byte
	api.checkVersion()
	version := api.Version

	switch api.Version {
	case "v2":
		path = fmt.Sprintf("department/%d/delete", deptNo)
	case "v5", "v6":
		// v6降级为v5
		version = "v5"
		path = "corp/department/delete"
		payload, err = json.Marshal(map[string]interface{}{
			"dept_no": deptNo,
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

// DeptByIntegrateId 根据集成模式通讯录的部门ID获取部门编号
func (api *DeptApiClient) DeptByIntegrateId(integrateId string) (responseBody *model.Dept, err error) {
	var path string
	api.checkVersion()

	switch api.Version {
	case "v2":
		path = "department/get_deptno_by_integrateid"
	case "v5", "v6":
		path = "corp/department/dept_no/get"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"integrate_id": integrateId,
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

	switch api.Version {
	case "v2":
		err = json.Unmarshal(response, &responseBody)
	case "v5", "v6":
		var deptResp model.DeptResponse
		err = json.Unmarshal(response, &deptResp)
		if err == nil {
			responseBody = &deptResp.Department
		}
	}
	return
}

// DepartmentImport 全量导入部门
func (api *DeptApiClient) DepartmentImport(departments []model.Dept) (responseBody *model.Response, err error) {
	var path string
	api.checkVersion()
	version := api.Version

	switch api.Version {
	case "v2":
		path = "department/import"
	case "v5", "v6":
		// v6降级为v5
		version = "v5"
		path = "corp/department/import"
	}

	payload, err := json.Marshal(map[string]interface{}{
		"departments": departments,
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

// DeptManagerGet 获取部门主管列表
func (api *DeptApiClient) DeptManagerGet(deptNo int) (responseBody *model.DeptManagerList, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"dept_no": deptNo,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v6",
		Method:  "POST",
		Path:    "corp/department/manager/get",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// DeptManagerUpdate 设置部门主管
func (api *DeptApiClient) DeptManagerUpdate(deptNo int, managers []string) (responseBody *model.DeptManagerList, err error) {
	payload, err := json.Marshal(map[string]interface{}{
		"dept_no":  deptNo,
		"managers": managers,
	})
	if err != nil {
		return
	}

	response, err := api.DoRequest(&base.RequestOption{
		Version: "v6",
		Method:  "POST",
		Path:    "corp/department/manager/update",
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}
