/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { FormDataApiClient } from '../../../src/api/jdy/form_data';
import { WorkflowApiClient } from '../../../src/api/jdy/workflow';
import { API_KEY, HOST } from '../../../src/constants/http_constant';

export const workflowTest = 'workflowTest';

// 真实接口测试示例：缺少应用、表单或对应操作的配置时会跳过。
// 建议配置测试专用流程：发起 -> 审批 -> 结束。
// 审批节点开启回退、转交、加签、否决的操作权限。
const workflowExampleConfig = {
    appId: '',
    entryId: '',
    transferUsername: '',
    addSignUsernames: [],
    enableRevoke: false // 流程允许发起人撤回后，再显式开启。
};

const commentOption = () => ({ comment: 'workflow 接口集成测试' });
const WORKFLOW_TEST_TIMEOUT = 30000;

describe('workflow api test', () => {
    const formDataApi = new FormDataApiClient(API_KEY, HOST, 'v5');
    const workflowApi = new WorkflowApiClient(API_KEY, HOST, 'v1');
    const configured = Boolean(workflowExampleConfig.appId && workflowExampleConfig.entryId);
    const runIfConfigured = configured ? test : test.skip;

    async function getInstance(instanceId) {
        const res = await workflowApi.instanceGet(instanceId, { tasks_type: 1 });
        expect(res).toBeTruthy();
        expect(res.instance_id).toEqual(instanceId);
        expect(res.app_id).toEqual(workflowExampleConfig.appId);
        expect(res.form_id).toEqual(workflowExampleConfig.entryId);
        return res;
    }

    async function getRunningTask(instanceId, flowId) {
        const instance = await getInstance(instanceId);
        expect(instance.status).toEqual(0);
        const matches = (instance.tasks || []).filter(
            (task) => task.status === 0 && task.flow_id === flowId
        );
        expect(matches.length).toEqual(1);
        const task = matches[0];
        expect(task.task_id).toBeTruthy();
        expect(task.assignee && task.assignee.username).toBeTruthy();
        return task;
    }

    async function withWorkflowInstance(fn) {
        const created = await formDataApi.singleDataCreate(
            workflowExampleConfig.appId,
            workflowExampleConfig.entryId,
            {},
            { isStartWorkflow: true }
        );
        expect(created && created.data && created.data._id).toBeTruthy();
        const instanceId = created.data._id;
        try {
            await getInstance(instanceId);
            await fn(instanceId);
        } finally {
            const removeResp = await formDataApi.singleDataRemove(
                workflowExampleConfig.appId,
                workflowExampleConfig.entryId,
                instanceId,
                {}
            );
            expect(removeResp.status).toEqual('success');
        }
    }

    runIfConfigured('queries', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const instance = await getInstance(instanceId);
            console.log('instanceGet result:' + JSON.stringify(instance));

            const comments = await workflowApi.approvalComments(
                workflowExampleConfig.appId,
                workflowExampleConfig.entryId,
                instanceId,
                {}
            );
            console.log('approvalComments result:' + JSON.stringify(comments));
            expect(comments).toBeTruthy();

            const logs = await workflowApi.instanceLogs(instanceId, ['comment'], {});
            console.log('instanceLogs result:' + JSON.stringify(logs));
            expect(logs).toBeTruthy();

            const task = await getRunningTask(instanceId, 1);
            const taskList = await workflowApi.taskList(task.assignee.username, { limit: 10 });
            console.log('taskList result:' + JSON.stringify(taskList));
            expect(taskList).toBeTruthy();

            const ccList = await workflowApi.ccList(task.assignee.username, { limit: 10 });
            console.log('ccList result:' + JSON.stringify(ccList));
            expect(ccList).toBeTruthy();
        });
    }, WORKFLOW_TEST_TIMEOUT);

    runIfConfigured('taskApprove', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const task = await getRunningTask(instanceId, 1);
            const res = await workflowApi.taskApprove(
                task.assignee.username,
                instanceId,
                task.task_id,
                commentOption()
            );
            console.log('taskApprove result:' + JSON.stringify(res));
            expect(res.status).toEqual('success');
        });
    }, WORKFLOW_TEST_TIMEOUT);

    const runIfTransfer = configured && workflowExampleConfig.transferUsername ? test : test.skip;
    runIfTransfer('taskTransfer', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const task = await getRunningTask(instanceId, 1);
            const res = await workflowApi.taskTransfer(
                task.assignee.username,
                instanceId,
                task.task_id,
                workflowExampleConfig.transferUsername,
                commentOption()
            );
            console.log('taskTransfer result:' + JSON.stringify(res));
            expect(res.status).toEqual('success');
            const current = await getRunningTask(instanceId, 1);
            expect(current.assignee.username).toEqual(workflowExampleConfig.transferUsername);
        });
    }, WORKFLOW_TEST_TIMEOUT);

    const runIfAddSign =
        configured && workflowExampleConfig.addSignUsernames.length > 0 ? test : test.skip;
    runIfAddSign('taskAddSign', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const task = await getRunningTask(instanceId, 1);
            const res = await workflowApi.taskAddSign(
                task.assignee.username,
                instanceId,
                task.task_id,
                0,
                workflowExampleConfig.addSignUsernames,
                commentOption()
            );
            console.log('taskAddSign result:' + JSON.stringify(res));
            expect(res.status).toEqual('success');
        });
    }, WORKFLOW_TEST_TIMEOUT);

    runIfConfigured('taskReject', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const task = await getRunningTask(instanceId, 1);
            const res = await workflowApi.taskReject(
                instanceId,
                task.task_id,
                task.assignee.username,
                commentOption()
            );
            console.log('taskReject result:' + JSON.stringify(res));
            expect(res.status).toEqual('success');
            const instance = await getInstance(instanceId);
            expect(instance.status).toEqual(1);
            expect(instance.result).toEqual(0);
        });
    }, WORKFLOW_TEST_TIMEOUT);

    runIfConfigured('taskRollback', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const task = await getRunningTask(instanceId, 1);
            const res = await workflowApi.taskRollback(
                task.assignee.username,
                instanceId,
                task.task_id,
                {
                    ...commentOption(),
                    flow_id: 0,
                    back_type: 1
                }
            );
            console.log('taskRollback result:' + JSON.stringify(res));
            expect(res.status).toEqual('success');
            await getRunningTask(instanceId, 0);
        });
    }, WORKFLOW_TEST_TIMEOUT);

    const runIfRevoke = configured && workflowExampleConfig.enableRevoke ? test : test.skip;
    runIfRevoke('taskRevoke', async () => {
        await withWorkflowInstance(async (instanceId) => {
            await getRunningTask(instanceId, 1);
            const instance = await getInstance(instanceId);
            const creatorUsername = instance.creator && instance.creator.username;
            expect(creatorUsername).toBeTruthy();
            const res = await workflowApi.taskRevoke(instanceId, creatorUsername, commentOption());
            console.log('taskRevoke result:' + JSON.stringify(res));
            expect(res.status).toEqual('success');
            const task = await getRunningTask(instanceId, 0);
            expect(task.assignee.username).toEqual(creatorUsername);
        });
    }, WORKFLOW_TEST_TIMEOUT);

    runIfConfigured('closeThenActivate', async () => {
        await withWorkflowInstance(async (instanceId) => {
            const target = await getRunningTask(instanceId, 1);
            const closeResp = await workflowApi.instanceClose(instanceId);
            console.log('instanceClose result:' + JSON.stringify(closeResp));
            expect(closeResp.status).toEqual('success');
            const closed = await getInstance(instanceId);
            expect(closed.status).toEqual(2);

            const activateResp = await workflowApi.instanceActivate(instanceId, target.flow_id);
            console.log('instanceActivate result:' + JSON.stringify(activateResp));
            expect(activateResp.status).toEqual('success');

            const activatedTask = await getRunningTask(instanceId, target.flow_id);
            const approveResp = await workflowApi.taskApprove(
                activatedTask.assignee.username,
                instanceId,
                activatedTask.task_id,
                commentOption()
            );
            expect(approveResp.status).toEqual('success');
        });
    }, WORKFLOW_TEST_TIMEOUT);
});
