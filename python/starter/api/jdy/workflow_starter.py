from jiandaoyun_api_demo.api.jdy.form_data import FormDataApiClient
from jiandaoyun_api_demo.api.jdy.workflow import WorkflowApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant
from jiandaoyun_api_demo.model.form.form_data_create_param import FormDataCreateParam
from jiandaoyun_api_demo.model.form.form_data_delete_param import FormDataDeleteParam

# 真实接口调用示例：请按实际测试流程填写以下配置。
# 建议配置测试专用流程：发起 -> 审批 -> 结束。
# 审批节点开启回退、转交、加签、否决的操作权限。
WORKFLOW_EXAMPLE_CONFIG = {
    'app_id': HttpConstant.APP_ID,
    'entry_id': HttpConstant.WORK_FLOW_ENTRY_ID,
    'transfer_username': '',
    'add_sign_usernames': [],
    'enable_revoke': False,  # 流程允许发起人撤回后，再显式开启。
}

formDataApiClient = FormDataApiClient(HttpConstant.API_KEY, HttpConstant.HOST)
workflowApiClient = WorkflowApiClient(HttpConstant.API_KEY, HttpConstant.HOST)


def comment_option():
    return {'comment': 'workflow 接口集成测试'}


def get_instance(instance_id):
    return workflowApiClient.instanceGet(instance_id, {'tasks_type': 1})


def get_running_task(instance_id, flow_id):
    instance = get_instance(instance_id)
    matches = [
        task for task in instance.get('tasks', [])
        if task.get('status') == 0 and task.get('flow_id') == flow_id
    ]
    if len(matches) != 1:
        raise RuntimeError(f"节点 {flow_id} 应有且仅有一个进行中的待办，实际数量：{len(matches)}")
    return matches[0]


def run_with_workflow_instance(fn):
    create_param = FormDataCreateParam(
        WORKFLOW_EXAMPLE_CONFIG['app_id'],
        WORKFLOW_EXAMPLE_CONFIG['entry_id'],
    )
    create_param.setData({})
    create_param.setIsStartWorkFlow(True)
    created = formDataApiClient.singleDataCreate(create_param)
    instance_id = created['data']['_id']
    try:
        fn(instance_id)
    finally:
        delete_param = FormDataDeleteParam(
            WORKFLOW_EXAMPLE_CONFIG['app_id'],
            WORKFLOW_EXAMPLE_CONFIG['entry_id'],
        )
        delete_param.setDataId(instance_id)
        formDataApiClient.singleDataRemove(delete_param)


def test_queries():
    def _run(instance_id):
        instance = get_instance(instance_id)
        print('instanceGet result:', instance)

        comments = workflowApiClient.approvalComments(
            WORKFLOW_EXAMPLE_CONFIG['app_id'],
            WORKFLOW_EXAMPLE_CONFIG['entry_id'],
            instance_id,
        )
        print('approvalComments result:', comments)

        logs = workflowApiClient.instanceLogs(instance_id, ['comment'])
        print('instanceLogs result:', logs)

        task = get_running_task(instance_id, 1)
        assignee = task['assignee']['username']
        print('taskList result:', workflowApiClient.taskList(assignee, {'limit': 10}))
        print('ccList result:', workflowApiClient.ccList(assignee, {'limit': 10}))

    run_with_workflow_instance(_run)


def test_task_approve():
    def _run(instance_id):
        task = get_running_task(instance_id, 1)
        result = workflowApiClient.taskApprove(
            task['assignee']['username'],
            instance_id,
            task['task_id'],
            comment_option(),
        )
        print('taskApprove result:', result)

    run_with_workflow_instance(_run)


def test_task_transfer():
    if not WORKFLOW_EXAMPLE_CONFIG['transfer_username']:
        print('skip taskTransfer: 未配置 transfer_username')
        return

    def _run(instance_id):
        task = get_running_task(instance_id, 1)
        result = workflowApiClient.taskTransfer(
            task['assignee']['username'],
            instance_id,
            task['task_id'],
            WORKFLOW_EXAMPLE_CONFIG['transfer_username'],
            comment_option(),
        )
        print('taskTransfer result:', result)

    run_with_workflow_instance(_run)


def test_task_add_sign():
    if not WORKFLOW_EXAMPLE_CONFIG['add_sign_usernames']:
        print('skip taskAddSign: 未配置 add_sign_usernames')
        return

    def _run(instance_id):
        task = get_running_task(instance_id, 1)
        result = workflowApiClient.taskAddSign(
            task['assignee']['username'],
            instance_id,
            task['task_id'],
            0,
            WORKFLOW_EXAMPLE_CONFIG['add_sign_usernames'],
            comment_option(),
        )
        print('taskAddSign result:', result)

    run_with_workflow_instance(_run)


def test_task_reject():
    def _run(instance_id):
        task = get_running_task(instance_id, 1)
        result = workflowApiClient.taskReject(
            instance_id,
            task['task_id'],
            task['assignee']['username'],
            comment_option(),
        )
        print('taskReject result:', result)

    run_with_workflow_instance(_run)


def test_task_rollback():
    def _run(instance_id):
        task = get_running_task(instance_id, 1)
        option = comment_option()
        option['flow_id'] = 0
        option['back_type'] = 1
        result = workflowApiClient.taskRollback(
            task['assignee']['username'],
            instance_id,
            task['task_id'],
            option,
        )
        print('taskRollback result:', result)

    run_with_workflow_instance(_run)


def test_task_revoke():
    if not WORKFLOW_EXAMPLE_CONFIG['enable_revoke']:
        print('skip taskRevoke: 未开启 enable_revoke')
        return

    def _run(instance_id):
        instance = get_instance(instance_id)
        creator_username = instance['creator']['username']
        result = workflowApiClient.taskRevoke(instance_id, creator_username, comment_option())
        print('taskRevoke result:', result)

    run_with_workflow_instance(_run)


def test_close_then_activate():
    def _run(instance_id):
        target = get_running_task(instance_id, 1)
        print('instanceClose result:', workflowApiClient.instanceClose(instance_id))
        print('instanceActivate result:', workflowApiClient.instanceActivate(instance_id, target['flow_id']))
        activated_task = get_running_task(instance_id, target['flow_id'])
        print(
            'taskApprove after activate result:',
            workflowApiClient.taskApprove(
                activated_task['assignee']['username'],
                instance_id,
                activated_task['task_id'],
                comment_option(),
            ),
        )

    run_with_workflow_instance(_run)


if __name__ == '__main__':
    test_queries()
    test_task_approve()
    test_task_transfer()
    test_task_add_sign()
    test_task_reject()
    test_task_rollback()
    test_task_revoke()
    test_close_then_activate()
