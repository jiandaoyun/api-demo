import unittest
from unittest.mock import patch

from jiandaoyun_api_demo.api.jdy.workflow import WorkflowApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

workflowApiClient = WorkflowApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

instance_id = "671619c7cda20728e6d89c52"
task_id = "task_123456"
username = "test_user"
transfer_username = "transfer_user"
add_sign_usernames = ["sign_user_1", "sign_user_2"]


class TestWorkflowApi(unittest.TestCase):

    # 测试 查询流程实例审批意见
    @patch.object(workflowApiClient, 'send_post')
    def test_approval_comments(self, mock_send_post):
        options = {'skip': 0}
        workflowApiClient.approvalComments(HttpConstant.APP_ID, HttpConstant.ENTRY_ID, instance_id, options)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(
            request_param.path,
            f"/v1/app/{HttpConstant.APP_ID}/entry/{HttpConstant.ENTRY_ID}/data/{instance_id}/approval_comments",
        )
        self.assertEqual(request_param.data, {'skip': 0})

    # 测试 查询流程实例信息（v6）
    @patch.object(workflowApiClient, 'send_post')
    def test_instance_get(self, mock_send_post):
        options = {'tasks_type': 1}
        workflowApiClient.instanceGet(instance_id, options)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/workflow/instance/get")
        self.assertEqual(request_param.data, {'tasks_type': 1, 'instance_id': instance_id})
        self.assertEqual(options, {'tasks_type': 1})

    # 测试 查询流程日志
    @patch.object(workflowApiClient, 'send_post')
    def test_instance_logs(self, mock_send_post):
        workflowApiClient.instanceLogs(instance_id, ['comment'], {'limit': 20})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/instance/logs")
        self.assertEqual(
            request_param.data,
            {'limit': 20, 'instance_id': instance_id, 'types': ['comment']},
        )

    # 测试 结束流程实例
    @patch.object(workflowApiClient, 'send_post')
    def test_instance_close(self, mock_send_post):
        workflowApiClient.instanceClose(instance_id)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/instance/close")
        self.assertEqual(request_param.data, {'instance_id': instance_id})

    # 测试 激活流程实例
    @patch.object(workflowApiClient, 'send_post')
    def test_instance_activate(self, mock_send_post):
        workflowApiClient.instanceActivate(instance_id, 1)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/instance/activate")
        self.assertEqual(request_param.data, {'instance_id': instance_id, 'flow_id': 1})

    # 测试 查询我的待办（v6）
    @patch.object(workflowApiClient, 'send_post')
    def test_task_list(self, mock_send_post):
        workflowApiClient.taskList(username, {'limit': 10, 'task_id': task_id})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/workflow/task/list")
        self.assertEqual(request_param.data, {'limit': 10, 'task_id': task_id, 'username': username})

    # 测试 流程待办提交
    @patch.object(workflowApiClient, 'send_post')
    def test_task_approve(self, mock_send_post):
        workflowApiClient.taskApprove(username, instance_id, task_id, {'comment': '同意'})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/task/approve")
        self.assertEqual(
            request_param.data,
            {'comment': '同意', 'username': username, 'instance_id': instance_id, 'task_id': task_id},
        )

    # 测试 流程待办回退（v2）
    @patch.object(workflowApiClient, 'send_post')
    def test_task_rollback(self, mock_send_post):
        workflowApiClient.taskRollback(
            username,
            instance_id,
            task_id,
            {'comment': '回退', 'flow_id': 0, 'back_type': 1},
        )
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v2/workflow/task/rollback")
        self.assertEqual(
            request_param.data,
            {
                'comment': '回退',
                'flow_id': 0,
                'back_type': 1,
                'username': username,
                'instance_id': instance_id,
                'task_id': task_id,
            },
        )

    # 测试 流程待办转交
    @patch.object(workflowApiClient, 'send_post')
    def test_task_transfer(self, mock_send_post):
        workflowApiClient.taskTransfer(
            username,
            instance_id,
            task_id,
            transfer_username,
            {'comment': '转交'},
        )
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/task/transfer")
        self.assertEqual(
            request_param.data,
            {
                'comment': '转交',
                'username': username,
                'instance_id': instance_id,
                'task_id': task_id,
                'transfer_username': transfer_username,
            },
        )

    # 测试 流程待办加签（v2）
    @patch.object(workflowApiClient, 'send_post')
    def test_task_add_sign(self, mock_send_post):
        workflowApiClient.taskAddSign(
            username,
            instance_id,
            task_id,
            0,
            add_sign_usernames,
            {'comment': '加签'},
        )
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v2/workflow/task/add_sign")
        self.assertEqual(
            request_param.data,
            {
                'comment': '加签',
                'username': username,
                'instance_id': instance_id,
                'task_id': task_id,
                'add_sign_type': 0,
                'add_sign_usernames': add_sign_usernames,
            },
        )

    # 测试 流程待办撤回（v2）
    @patch.object(workflowApiClient, 'send_post')
    def test_task_revoke(self, mock_send_post):
        workflowApiClient.taskRevoke(instance_id, username, {'comment': '撤回'})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v2/workflow/task/revoke")
        self.assertEqual(
            request_param.data,
            {'comment': '撤回', 'instance_id': instance_id, 'username': username},
        )

    # 测试 流程待办否决
    @patch.object(workflowApiClient, 'send_post')
    def test_task_reject(self, mock_send_post):
        workflowApiClient.taskReject(instance_id, task_id, username, {'comment': '否决'})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/task/reject")
        self.assertEqual(
            request_param.data,
            {'comment': '否决', 'instance_id': instance_id, 'task_id': task_id, 'username': username},
        )

    # 测试 查询抄送列表
    @patch.object(workflowApiClient, 'send_post')
    def test_cc_list(self, mock_send_post):
        workflowApiClient.ccList(username, {'limit': 10})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/workflow/cc/list")
        self.assertEqual(request_param.data, {'limit': 10, 'username': username})
