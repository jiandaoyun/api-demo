package api.jdy;

import constants.HttpConstant;
import model.form.FormDataCreateParam;
import model.form.FormDataDeleteParam;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程相关接口调用示例
 * 建议配置测试专用流程：发起 -> 审批 -> 结束。
 * 审批节点开启回退、转交、加签、否决的操作权限。
 */
public class WorkflowApiClientStarter {

    private static final String APP_ID = HttpConstant.APP_ID;
    private static final String ENTRY_ID = HttpConstant.WORK_FLOW_ENTRY_ID;
    private static final String TRANSFER_USERNAME = "";
    private static final List<String> ADD_SIGN_USERNAMES = Collections.emptyList();
    // 流程允许发起人撤回后，再显式开启。
    private static final boolean ENABLE_REVOKE = false;

    private static final FormDataApiClient formDataApiClient =
            new FormDataApiClient(HttpConstant.API_KEY, HttpConstant.HOST);
    private static final WorkflowApiClient workflowApiClient =
            new WorkflowApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @FunctionalInterface
    private interface InstanceAction {
        void run(String instanceId) throws Exception;
    }

    public static void main(String[] args) throws Exception {
        testQueries();
        testTaskApprove();
        testTaskTransfer();
        testTaskAddSign();
        testTaskReject();
        testTaskRollback();
        testTaskRevoke();
        testCloseThenActivate();
    }

    private static Map<String, Object> commentOption() {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "workflow 接口集成测试");
        return options;
    }

    private static Map<String, Object> getInstance(String instanceId) throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("tasks_type", 1);
        return workflowApiClient.instanceGet(instanceId, options, null);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getRunningTask(String instanceId, int flowId) throws Exception {
        Map<String, Object> instance = getInstance(instanceId);
        List<Map<String, Object>> tasks = (List<Map<String, Object>>) instance.get("tasks");
        List<Map<String, Object>> matches = new ArrayList<>();
        if (tasks != null) {
            for (Map<String, Object> task : tasks) {
                Number status = (Number) task.get("status");
                Number taskFlowId = (Number) task.get("flow_id");
                if (status != null && status.intValue() == 0
                        && taskFlowId != null && taskFlowId.intValue() == flowId) {
                    matches.add(task);
                }
            }
        }
        if (matches.size() != 1) {
            throw new RuntimeException("节点 " + flowId + " 应有且仅有一个进行中的待办，实际数量：" + matches.size());
        }
        return matches.get(0);
    }

    @SuppressWarnings("unchecked")
    private static String getAssigneeUsername(Map<String, Object> task) {
        Map<String, Object> assignee = (Map<String, Object>) task.get("assignee");
        return assignee.get("username").toString();
    }

    @SuppressWarnings("unchecked")
    private static void runWithWorkflowInstance(InstanceAction action) throws Exception {
        FormDataCreateParam createParam = new FormDataCreateParam(APP_ID, ENTRY_ID, new HashMap<>());
        createParam.setIs_start_workflow(true);
        Map<String, Object> created = formDataApiClient.singleDataCreate(createParam, null);
        Map<String, Object> data = (Map<String, Object>) created.get("data");
        String instanceId = data.get("_id").toString();
        try {
            action.run(instanceId);
        } finally {
            FormDataDeleteParam deleteParam = new FormDataDeleteParam(APP_ID, ENTRY_ID, instanceId);
            formDataApiClient.singleDataRemove(deleteParam, null);
        }
    }

    private static void testQueries() throws Exception {
        runWithWorkflowInstance(instanceId -> {
            System.out.println("instanceGet result \n" + getInstance(instanceId));
            System.out.println("approvalComments result \n"
                    + workflowApiClient.approvalComments(APP_ID, ENTRY_ID, instanceId, null, null));
            System.out.println("instanceLogs result \n"
                    + workflowApiClient.instanceLogs(instanceId, Collections.singletonList("comment"), null, null));

            Map<String, Object> task = getRunningTask(instanceId, 1);
            String assignee = getAssigneeUsername(task);
            Map<String, Object> listOptions = new HashMap<>();
            listOptions.put("limit", 10);
            System.out.println("taskList result \n" + workflowApiClient.taskList(assignee, listOptions, null));
            System.out.println("ccList result \n" + workflowApiClient.ccList(assignee, listOptions, null));
        });
    }

    private static void testTaskApprove() throws Exception {
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> task = getRunningTask(instanceId, 1);
            Map<String, Object> result = workflowApiClient.taskApprove(
                    getAssigneeUsername(task), instanceId, task.get("task_id").toString(), commentOption(), null);
            System.out.println("taskApprove result \n" + result);
        });
    }

    private static void testTaskTransfer() throws Exception {
        if (TRANSFER_USERNAME.isEmpty()) {
            System.out.println("skip taskTransfer: 未配置 TRANSFER_USERNAME");
            return;
        }
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> task = getRunningTask(instanceId, 1);
            Map<String, Object> result = workflowApiClient.taskTransfer(
                    getAssigneeUsername(task), instanceId, task.get("task_id").toString(),
                    TRANSFER_USERNAME, commentOption(), null);
            System.out.println("taskTransfer result \n" + result);
        });
    }

    private static void testTaskAddSign() throws Exception {
        if (ADD_SIGN_USERNAMES.isEmpty()) {
            System.out.println("skip taskAddSign: 未配置 ADD_SIGN_USERNAMES");
            return;
        }
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> task = getRunningTask(instanceId, 1);
            Map<String, Object> result = workflowApiClient.taskAddSign(
                    getAssigneeUsername(task), instanceId, task.get("task_id").toString(),
                    0, ADD_SIGN_USERNAMES, commentOption(), null);
            System.out.println("taskAddSign result \n" + result);
        });
    }

    private static void testTaskReject() throws Exception {
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> task = getRunningTask(instanceId, 1);
            Map<String, Object> result = workflowApiClient.taskReject(
                    instanceId, task.get("task_id").toString(), getAssigneeUsername(task), commentOption(), null);
            System.out.println("taskReject result \n" + result);
        });
    }

    private static void testTaskRollback() throws Exception {
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> task = getRunningTask(instanceId, 1);
            Map<String, Object> option = commentOption();
            option.put("flow_id", 0);
            option.put("back_type", 1);
            Map<String, Object> result = workflowApiClient.taskRollback(
                    getAssigneeUsername(task), instanceId, task.get("task_id").toString(), option, null);
            System.out.println("taskRollback result \n" + result);
        });
    }

    @SuppressWarnings("unchecked")
    private static void testTaskRevoke() throws Exception {
        if (!ENABLE_REVOKE) {
            System.out.println("skip taskRevoke: 未开启 ENABLE_REVOKE");
            return;
        }
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> instance = getInstance(instanceId);
            Map<String, Object> creator = (Map<String, Object>) instance.get("creator");
            String creatorUsername = creator.get("username").toString();
            Map<String, Object> result = workflowApiClient.taskRevoke(instanceId, creatorUsername, commentOption(), null);
            System.out.println("taskRevoke result \n" + result);
        });
    }

    private static void testCloseThenActivate() throws Exception {
        runWithWorkflowInstance(instanceId -> {
            Map<String, Object> target = getRunningTask(instanceId, 1);
            int flowId = ((Number) target.get("flow_id")).intValue();
            System.out.println("instanceClose result \n" + workflowApiClient.instanceClose(instanceId, null));
            System.out.println("instanceActivate result \n" + workflowApiClient.instanceActivate(instanceId, flowId, null));
            Map<String, Object> activatedTask = getRunningTask(instanceId, flowId);
            System.out.println("taskApprove after activate result \n" + workflowApiClient.taskApprove(
                    getAssigneeUsername(activatedTask), instanceId,
                    activatedTask.get("task_id").toString(), commentOption(), null));
        });
    }
}
