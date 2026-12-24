/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { ApiClient } from '../../base/api_client';
import { WORKFLOW_BASE_PATH } from '../../constants/http_constant';

export class WorkflowApiClient extends ApiClient {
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
     * 获取单条表单流程数据的审批意见
     */
    async approvalComments(appId, entryId, dataId, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: `app/${appId}/entry/${entryId}/data/${dataId}/approval_comments`,
            payload: {
                ...options
            }
        });
    }

    /**
     * 查询流程实例信息（v6）
     */
    async instanceGet(instanceId, options = {}) {
        return await this.doRequest({
            version: 'v6',
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'instance/get',
            payload: {
                ...options,
                instance_id: instanceId
            }
        });
    }

    /**
     * 查询流程日志
     */
    async instanceLogs(instanceId, types, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'instance/logs',
            payload: {
                ...options,
                instance_id: instanceId,
                types
            }
        });
    }

    /**
     * 结束流程实例
     */
    async instanceClose(instanceId) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'instance/close',
            payload: {
                instance_id: instanceId
            }
        });
    }

    /**
     * 激活流程实例
     */
    async instanceActivate(instanceId, flowId) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'instance/activate',
            payload: {
                instance_id: instanceId,
                flow_id: flowId
            }
        });
    }

    /**
     * 查询我的待办（v6）
     */
    async taskList(username, options = {}) {
        return await this.doRequest({
            version: 'v6',
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/list',
            payload: {
                ...options,
                username
            }
        });
    }

    /**
     * 流程待办提交
     */
    async taskApprove(username, instanceId, taskId, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/approve',
            payload: {
                ...options,
                username,
                instance_id: instanceId,
                task_id: taskId
            }
        });
    }

    /**
     * 流程待办回退（v2）
     */
    async taskRollback(username, instanceId, taskId, options = {}) {
        return await this.doRequest({
            version: 'v2',
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/rollback',
            payload: {
                ...options,
                username,
                instance_id: instanceId,
                task_id: taskId
            }
        });
    }

    /**
     * 流程待办转交
     */
    async taskTransfer(username, instanceId, taskId, transferUsername, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/transfer',
            payload: {
                ...options,
                username,
                instance_id: instanceId,
                task_id: taskId,
                transfer_username: transferUsername
            }
        });
    }

    /**
     * 流程待办加签（v2）
     */
    async taskAddSign(username, instanceId, taskId, addSignType, addSignUsernames, options = {}) {
        return await this.doRequest({
            version: 'v2',
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/add_sign',
            payload: {
                ...options,
                username,
                instance_id: instanceId,
                task_id: taskId,
                add_sign_type: addSignType,
                add_sign_usernames: addSignUsernames
            }
        });
    }

    /**
     * 流程待办撤回（v2）
     */
    async taskRevoke(instanceId, username, options = {}) {
        return await this.doRequest({
            version: 'v2',
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/revoke',
            payload: {
                ...options,
                instance_id: instanceId,
                username
            }
        });
    }

    /**
     * 流程待办否决
     */
    async taskReject(instanceId, taskId, username, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'task/reject',
            payload: {
                ...options,
                instance_id: instanceId,
                task_id: taskId,
                username
            }
        });
    }

    /**
     * 查询抄送列表
     */
    async ccList(username, options = {}) {
        return await this.doRequest({
            method: 'POST',
            path: WORKFLOW_BASE_PATH + 'cc/list',
            payload: {
                ...options,
                username
            }
        });
    }
}
