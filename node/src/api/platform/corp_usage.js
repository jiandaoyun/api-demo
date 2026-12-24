/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { ApiClient } from '../../base/api_client';
import { CORP_USAGE_BASE_PATH } from '../../constants/http_constant';

export class CorpUsageApiClient extends ApiClient {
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
     * 获取平台资源用量统计
     */
    async usageOverview(options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: CORP_USAGE_BASE_PATH + 'overview',
            payload: {
                ...options
            }
        });
    }

    /**
     * 获取应用资源用量统计
     */
    async usageAppMetrics(options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: CORP_USAGE_BASE_PATH + 'app_metrics',
            payload: {
                ...options
            }
        });
    }

    /**
     * 获取成员资源用量统计
     */
    async usageMemberMetrics(options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: CORP_USAGE_BASE_PATH + 'member_metrics',
            payload: {
                ...options
            }
        });
    }
}
