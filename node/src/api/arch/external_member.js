/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { ApiClient } from '../../base/api_client';
import { EXTERNAL_MEMBER_BASE_PATH } from '../../constants/http_constant';

export class ExternalMemberApiClient extends ApiClient {
    validVersions = ['v6'];
    defaultVersion = 'v6';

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
     * 获取外部用户信息
     */
    async userInfo(username) {
        return await this.doRequest({
            method: 'POST',
            path: EXTERNAL_MEMBER_BASE_PATH + 'get',
            payload: {
                username
            }
        });
    }

    /**
     * 修改外部用户
     */
    async userUpdate(username, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: EXTERNAL_MEMBER_BASE_PATH + 'update',
            payload: {
                ...options,
                username
            }
        });
    }

    /**
     * 删除外部用户
     */
    async userDelete(username) {
        return await this.doRequest({
            method: 'POST',
            path: EXTERNAL_MEMBER_BASE_PATH + 'delete',
            payload: {
                username
            }
        });
    }

    /**
     * 批量删除外部用户
     */
    async userBatchDelete(usernames) {
        return await this.doRequest({
            method: 'POST',
            path: EXTERNAL_MEMBER_BASE_PATH + 'batch_delete',
            payload: {
                usernames
            }
        });
    }
}
