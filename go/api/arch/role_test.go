/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/13
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"testing"

	"github.com/stretchr/testify/assert"
)

var roleGroupNo = 0
var roleNo = 0
var roleMemberUsername = ""

func TestRoleApi(t *testing.T) {
	api := new(RoleApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	t.Run("RoleList", func(t *testing.T) {
		roleList, err := api.RoleList(map[string]interface{}{
			"skip":  0,
			"limit": 10,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(roleList))
			if len(roleList.Roles) > 0 && roleGroupNo == 0 {
				roleGroupNo = roleList.Roles[0].GroupNo
			}
		}
	})

	t.Run("RoleCreate", func(t *testing.T) {
		role, err := api.RoleCreate("Demo测试角色", roleGroupNo)
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(role))
			roleNo = role.RoleNo
		}
	})

	t.Run("RoleUpdate", func(t *testing.T) {
		role, err := api.RoleUpdate(roleNo, roleGroupNo, map[string]interface{}{
			"name": "Demo测试角色更新",
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(role))
		}
	})

	t.Run("RoleAddMembers", func(t *testing.T) {
		if roleMemberUsername == "" {
			t.Skip("请先配置 roleMemberUsername")
		}
		response, err := api.RoleAddMembers(roleNo, []string{roleMemberUsername})
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "success", response.Status)
		}
	})

	t.Run("RoleMemberList", func(t *testing.T) {
		memberList, err := api.RoleMemberList(roleNo, map[string]interface{}{
			"skip":  0,
			"limit": 10,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(memberList))
		}
	})

	t.Run("RoleRemoveMembers", func(t *testing.T) {
		if roleMemberUsername == "" {
			t.Skip("请先配置 roleMemberUsername")
		}
		response, err := api.RoleRemoveMembers(roleNo, []string{roleMemberUsername})
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "success", response.Status)
		}
	})

	t.Run("RoleDelete", func(t *testing.T) {
		response, err := api.RoleDelete(roleNo)
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(response))
		}
	})
}
