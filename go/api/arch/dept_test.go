/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"math"
	"testing"

	"github.com/stretchr/testify/assert"
)

var deptNo = math.MinInt

// 以下两项依赖特定企业模式或会产生全量覆盖影响，默认留空跳过，按需配置后再运行：
// 1. IntegrateId：仅集成模式通讯录可用，填写第三方集成部门 ID
// 2. ImportDepartments：全量导入部门会以 dept_no 为主键覆盖企业部门树，请在测试专用企业配置完整部门列表后再开启
var deptExampleConfig = struct {
	IntegrateId       string
	ImportDepartments []model.Dept
}{
	IntegrateId:       "",
	ImportDepartments: nil,
}

func TestDeptApi(t *testing.T) {
	api := new(DeptApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	t.Run("DeptCreate", func(t *testing.T) {
		dept, err := api.DeptCreate("Demo研发部门", map[string]interface{}{})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(dept))
			deptNo = dept.Department.DeptNo
		}
	})

	t.Run("DeptUpdate", func(t *testing.T) {
		dept, err := api.DeptUpdate(deptNo, map[string]interface{}{
			"name": "Demo测试部门",
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(dept))
		}
	})

	t.Run("DeptList", func(t *testing.T) {
		deptList, err := api.DeptList(deptNo, map[string]interface{}{
			"has_child": true,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(deptList))
		}
	})

	t.Run("DeptManagerGet", func(t *testing.T) {
		managers, err := api.DeptManagerGet(deptNo)
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(managers))
		}
	})

	t.Run("DeptManagerUpdate", func(t *testing.T) {
		managers, err := api.DeptManagerUpdate(deptNo, []string{})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(managers))
		}
	})

	t.Run("DeptDelete", func(t *testing.T) {
		response, err := api.DeptDelete(deptNo)
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "success", response.Status)
		}
	})

	t.Run("DeptByIntegrateId", func(t *testing.T) {
		if deptExampleConfig.IntegrateId == "" {
			t.Skip("仅集成模式通讯录可用，未配置 deptExampleConfig.IntegrateId，跳过 DeptByIntegrateId")
		}
		dept, err := api.DeptByIntegrateId(deptExampleConfig.IntegrateId)
		if err != nil {
			t.Error(err)
		} else {
			assert.NotNil(t, dept)
			t.Log(base.JsonIndentString(dept))
		}
	})

	t.Run("DepartmentImport", func(t *testing.T) {
		if len(deptExampleConfig.ImportDepartments) == 0 {
			t.Skip("全量导入部门会覆盖企业部门树，未配置 deptExampleConfig.ImportDepartments，跳过 DepartmentImport")
		}
		response, err := api.DepartmentImport(deptExampleConfig.ImportDepartments)
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "success", response.Status)
			t.Log(base.JsonIndentString(response))
		}
	})
}
