/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { ApiClient } from '../../base/api_client';
import { AUDIT_LOG_BASE_PATH } from '../../constants/http_constant';

export class AuditLogApiClient extends ApiClient {
    validVersions = ['v1'];
    defaultVersion = 'v1';

    /**
     * check version
     */
    async doRequest(options) {
        if (!this.validVersions.includes(this.version)) {
            this.version = this.defaultVersion;
        }
        return super.doRequest(options);
    }

    /**
     * 获取审计日志类型定义
     */
    async auditLogDomains() {
        return await this.doRequest({
            method: 'POST',
            path: AUDIT_LOG_BASE_PATH + 'domains',
            payload: {}
        });
    }

    /**
     * 获取审计日志明细
     */
    async auditLogList(domain, timeRange, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: AUDIT_LOG_BASE_PATH + 'list',
            payload: {
                ...options,
                domain,
                time_range: timeRange
            }
        });
    }
}
