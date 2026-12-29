/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package platform

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"testing"
)

func TestCorpUsageApi(t *testing.T) {
	api := new(CorpUsageApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	t.Run("UsageOverview", func(t *testing.T) {
		overview, err := api.UsageOverview(map[string]interface{}{})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(overview))
		}
	})

	t.Run("UsageAppMetrics", func(t *testing.T) {
		appMetrics, err := api.UsageAppMetrics(map[string]interface{}{
			"skip":  0,
			"limit": 20,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(appMetrics))
		}
	})

	t.Run("UsageMemberMetrics", func(t *testing.T) {
		memberMetrics, err := api.UsageMemberMetrics(map[string]interface{}{
			"skip":  0,
			"limit": 20,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(memberMetrics))
		}
	})
}
