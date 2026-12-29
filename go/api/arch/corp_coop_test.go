/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
 */

package arch

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"testing"
)

var corpCoopUsername = ""

func TestCorpCoopApi(t *testing.T) {
	api := new(CorpCoopApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	t.Run("CorpCoopDepartList", func(t *testing.T) {
		corpCoopDepartList, err := api.CorpCoopDepartList(map[string]interface{}{})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(corpCoopDepartList))
		}
	})

	t.Run("CorpCoopMemberList", func(t *testing.T) {
		corpCoopMemberList, err := api.CorpCoopMemberList(map[string]interface{}{})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(corpCoopMemberList))
			if len(corpCoopMemberList.MemberList) > 0 && corpCoopUsername == "" {
				corpCoopUsername = corpCoopMemberList.MemberList[0].Username
			}
		}
	})

	t.Run("CorpCoopUserInfo", func(t *testing.T) {
		if corpCoopUsername == "" {
			t.Skip("当前企业无企业互联对接人，跳过 CorpCoopUserInfo")
		}
		user, err := api.CorpCoopUserInfo(corpCoopUsername)
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(user))
		}
	})
}
