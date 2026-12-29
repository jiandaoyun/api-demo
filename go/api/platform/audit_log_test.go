/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package platform

import (
	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
	"testing"
	"time"
)

func TestAuditLogApi(t *testing.T) {
	api := new(AuditLogApiClient)
	api.ApiClient = &base.ApiClient{
		ApiKey: base.ApiKey,
		Host:   base.Host,
	}

	auditDomain := "login"

	t.Run("AuditLogDomains", func(t *testing.T) {
		domains, err := api.AuditLogDomains()
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(domains))
			if len(domains.Domains) > 0 {
				auditDomain = domains.Domains[0].Domain
			}
		}
	})

	t.Run("AuditLogList", func(t *testing.T) {
		now := time.Now().UTC()
		timeRange := model.AuditLogTimeRange{
			Start: now.AddDate(0, 0, -7).Format("2006-01-02T15:04:05.000Z"),
			End:   now.Format("2006-01-02T15:04:05.000Z"),
		}
		list, err := api.AuditLogList(auditDomain, timeRange, map[string]interface{}{
			"limit": 20,
		})
		if err != nil {
			t.Error(err)
		} else {
			t.Log(base.JsonIndentString(list))
		}
	})
}
