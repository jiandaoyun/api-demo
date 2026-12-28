from ...constants.http_constant import HttpConstant
from ...model.http.http_request_param import HttpRequestParam
from ...model.http.api_client import ApiClient

# 合法的版本
valid_versions = ('v1',)
# 默认版本
default_version = 'v1'


class WorkflowApiClient(ApiClient):

    def __init__(self, api_key, host):
        ApiClient.__init__(self, api_key, host, valid_versions, default_version)

    @staticmethod
    def _build_payload(options, required_fields):
        payload = dict(options) if options else {}
        payload.update(required_fields)
        return payload

    """
    查询流程实例审批意见（v1）
    Arguments:
        app_id: str 应用 id
        entry_id: str 表单 id
        data_id: str 数据 id
        options: dict 可选参数，如 skip
        version: 版本
    """

    def approvalComments(self, app_id, entry_id, data_id, options=None, version=default_version):
        path = HttpConstant.WORKFLOW_APPROVAL_COMMENTS_PATH.format(
            version=self.getValidVersion(version),
            app_id=app_id,
            entry_id=entry_id,
            data_id=data_id,
        )
        payload = dict(options) if options else {}
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    查询流程实例信息（v6）
    Arguments:
        instance_id: str 流程实例 id
        options: dict 可选参数，如 tasks_type
        version: 版本
    """

    def instanceGet(self, instance_id, options=None, version='v6'):
        path = HttpConstant.WORKFLOW_PATH.format(
            version='v6',
            suffix='instance/get',
        )
        payload = self._build_payload(options, {'instance_id': instance_id})
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    查询流程日志（v1）
    Arguments:
        instance_id: str 流程实例 id
        types: list[str] 日志类型列表
        options: dict 可选参数
        version: 版本
    """

    def instanceLogs(self, instance_id, types, options=None, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='instance/logs',
        )
        payload = self._build_payload(options, {
            'instance_id': instance_id,
            'types': types,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    结束流程实例（v1）
    Arguments:
        instance_id: str 流程实例 id
        version: 版本
    """

    def instanceClose(self, instance_id, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='instance/close',
        )
        request_param = HttpRequestParam(path, {'instance_id': instance_id})
        return self.send_post(request_param)

    """
    激活流程实例（v1）
    Arguments:
        instance_id: str 流程实例 id
        flow_id: int 流程节点 id
        version: 版本
    """

    def instanceActivate(self, instance_id, flow_id, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='instance/activate',
        )
        request_param = HttpRequestParam(path, {
            'instance_id': instance_id,
            'flow_id': flow_id,
        })
        return self.send_post(request_param)

    """
    查询我的待办（v6）
    Arguments:
        username: str 成员编号
        options: dict 可选参数，如 limit、task_id（上一页末条待办的 task_id）
        version: 版本
    """

    def taskList(self, username, options=None, version='v6'):
        path = HttpConstant.WORKFLOW_PATH.format(
            version='v6',
            suffix='task/list',
        )
        payload = self._build_payload(options, {'username': username})
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    流程待办提交（v1）
    Arguments:
        username: str 处理人成员编号
        instance_id: str 流程实例 id
        task_id: str 待办任务 id
        options: dict 可选参数，如 comment
        version: 版本
    """

    def taskApprove(self, username, instance_id, task_id, options=None, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='task/approve',
        )
        payload = self._build_payload(options, {
            'username': username,
            'instance_id': instance_id,
            'task_id': task_id,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    流程待办回退（v2）
    Arguments:
        username: str 处理人成员编号
        instance_id: str 流程实例 id
        task_id: str 待办任务 id
        options: dict 可选参数，如 comment、flow_id、back_type
        version: 版本
    """

    def taskRollback(self, username, instance_id, task_id, options=None, version='v2'):
        path = HttpConstant.WORKFLOW_PATH.format(
            version='v2',
            suffix='task/rollback',
        )
        payload = self._build_payload(options, {
            'username': username,
            'instance_id': instance_id,
            'task_id': task_id,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    流程待办转交（v1）
    Arguments:
        username: str 处理人成员编号
        instance_id: str 流程实例 id
        task_id: str 待办任务 id
        transfer_username: str 转交目标成员编号
        options: dict 可选参数，如 comment
        version: 版本
    """

    def taskTransfer(self, username, instance_id, task_id, transfer_username, options=None, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='task/transfer',
        )
        payload = self._build_payload(options, {
            'username': username,
            'instance_id': instance_id,
            'task_id': task_id,
            'transfer_username': transfer_username,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    流程待办加签（v2）
    Arguments:
        username: str 处理人成员编号
        instance_id: str 流程实例 id
        task_id: str 待办任务 id
        add_sign_type: int 加签类型
        add_sign_usernames: list[str] 加签成员编号列表
        options: dict 可选参数，如 comment
        version: 版本
    """

    def taskAddSign(self, username, instance_id, task_id, add_sign_type, add_sign_usernames, options=None,
                    version='v2'):
        path = HttpConstant.WORKFLOW_PATH.format(
            version='v2',
            suffix='task/add_sign',
        )
        payload = self._build_payload(options, {
            'username': username,
            'instance_id': instance_id,
            'task_id': task_id,
            'add_sign_type': add_sign_type,
            'add_sign_usernames': add_sign_usernames,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    流程待办撤回（v2）
    Arguments:
        instance_id: str 流程实例 id
        username: str 操作人成员编号
        options: dict 可选参数，如 task_id、comment
        version: 版本
    """

    def taskRevoke(self, instance_id, username, options=None, version='v2'):
        path = HttpConstant.WORKFLOW_PATH.format(
            version='v2',
            suffix='task/revoke',
        )
        payload = self._build_payload(options, {
            'instance_id': instance_id,
            'username': username,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    流程待办否决（v1）
    Arguments:
        instance_id: str 流程实例 id
        task_id: str 待办任务 id
        username: str 处理人成员编号
        options: dict 可选参数，如 comment
        version: 版本
    """

    def taskReject(self, instance_id, task_id, username, options=None, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='task/reject',
        )
        payload = self._build_payload(options, {
            'instance_id': instance_id,
            'task_id': task_id,
            'username': username,
        })
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    查询抄送列表（v1）
    Arguments:
        username: str 成员编号
        options: dict 可选参数，如 skip、limit
        version: 版本
    """

    def ccList(self, username, options=None, version=default_version):
        path = HttpConstant.WORKFLOW_PATH.format(
            version=self.getValidVersion(version),
            suffix='cc/list',
        )
        payload = self._build_payload(options, {'username': username})
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)
