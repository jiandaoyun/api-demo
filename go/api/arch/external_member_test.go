/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package arch

import (
	"testing"

	"github.com/jiandaoyun/api-demo/go/base"

	"github.com/stretchr/testify/assert"
)

// 外部成员删除后不会恢复，请新建临时外部成员用于测试
var ExternalUserName = ""

func TestExternalMemberApi(t *testing.T) {
	api := new(ExternalMemberApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	t.Run("UserInfo", func(t *testing.T) {
		user, err := api.UserInfo(ExternalUserName)
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, ExternalUserName, user.User.Username)
			t.Log(base.JsonIndentString(user))
		}
	})

	t.Run("UserUpdate", func(t *testing.T) {
		user, err := api.UserUpdate(ExternalUserName, map[string]interface{}{
			"name": "外部小简",
		})
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "外部小简", user.User.Name)
			t.Log(base.JsonIndentString(user))
		}
	})

	t.Run("UserDelete", func(t *testing.T) {
		response, err := api.UserDelete(ExternalUserName)
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "success", response.Status)
		}
	})

	t.Run("UserBatchDelete", func(t *testing.T) {
		response, err := api.UserBatchDelete([]string{ExternalUserName})
		if err != nil {
			t.Error(err)
		} else {
			assert.Equal(t, "success", response.Status)
		}
	})
}
