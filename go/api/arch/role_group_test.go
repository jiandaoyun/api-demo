/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"testing"

	"github.com/stretchr/testify/assert"
)

var createdRoleGroupNo = 0

func TestRoleGroupApi(t *testing.T) {
	api := new(RoleGroupApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	t.Run("RoleGroupList", func(t *testing.T) {
		roleGroupList, err := api.RoleGroupList(map[string]interface{}{
			"skip":  0,
			"limit": 10,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(roleGroupList))
		}
	})

	t.Run("RoleGroupCreate", func(t *testing.T) {
		roleGroup, err := api.RoleGroupCreate("Demo测试角色组")
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(roleGroup))
			createdRoleGroupNo = roleGroup.GroupNo
		}
	})

	t.Run("RoleGroupUpdate", func(t *testing.T) {
		roleGroup, err := api.RoleGroupUpdate(createdRoleGroupNo, "Demo测试角色组更新")
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(roleGroup))
		}
	})

	t.Run("RoleGroupDelete", func(t *testing.T) {
		response, err := api.RoleGroupDelete(createdRoleGroupNo)
		if err != nil {
			t.Error(err)
		} else if response != nil {
			assert.Equal(t, "success", response.Status)
		}
	})
}
