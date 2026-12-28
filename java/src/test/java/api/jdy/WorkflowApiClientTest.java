package api.jdy;

import constants.HttpConstant;
import model.http.HttpRequestParam;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.APP_ID;
import static constants.HttpConstant.ENTRY_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

/**
 * 流程相关接口测试
 */
public class WorkflowApiClientTest {

    private static final WorkflowApiClient workflowApiClient =
            new WorkflowApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    private static final String INSTANCE_ID = "671619c7cda20728e6d89c52";
    private static final String TASK_ID = "task_123456";
    private static final String USERNAME = "test_user";
    private static final String TRANSFER_USERNAME = "transfer_user";
    private static final List<String> ADD_SIGN_USERNAMES = Arrays.asList("sign_user_1", "sign_user_2");

    @Test
    @DisplayName("test approvalComments")
    public void approvalComments() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("skip", 0);

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.approvalComments(APP_ID, ENTRY_ID, INSTANCE_ID, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/app/" + APP_ID + "/entry/" + ENTRY_ID + "/data/" + INSTANCE_ID + "/approval_comments", req.getPath());
        assertEquals(0, req.getData().get("skip"));
    }

    @Test
    @DisplayName("test instanceGet")
    public void instanceGet() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("tasks_type", 1);

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.instanceGet(INSTANCE_ID, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v6/workflow/instance/get", req.getPath());
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(1, req.getData().get("tasks_type"));
        assertFalse(options.containsKey("instance_id"));
    }

    @Test
    @DisplayName("test instanceLogs")
    public void instanceLogs() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("limit", 20);
        List<String> types = Collections.singletonList("comment");

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.instanceLogs(INSTANCE_ID, types, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/instance/logs", req.getPath());
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(types, req.getData().get("types"));
        assertEquals(20, req.getData().get("limit"));
    }

    @Test
    @DisplayName("test instanceClose")
    public void instanceClose() throws Exception {
        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.instanceClose(INSTANCE_ID, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/instance/close", req.getPath());
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
    }

    @Test
    @DisplayName("test instanceActivate")
    public void instanceActivate() throws Exception {
        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.instanceActivate(INSTANCE_ID, 1, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/instance/activate", req.getPath());
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(1, req.getData().get("flow_id"));
    }

    @Test
    @DisplayName("test taskList")
    public void taskList() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("limit", 10);
        options.put("task_id", TASK_ID);

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskList(USERNAME, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v6/workflow/task/list", req.getPath());
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals(10, req.getData().get("limit"));
        assertEquals(TASK_ID, req.getData().get("task_id"));
    }

    @Test
    @DisplayName("test taskApprove")
    public void taskApprove() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "同意");

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskApprove(USERNAME, INSTANCE_ID, TASK_ID, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/task/approve", req.getPath());
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(TASK_ID, req.getData().get("task_id"));
        assertEquals("同意", req.getData().get("comment"));
    }

    @Test
    @DisplayName("test taskRollback")
    public void taskRollback() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "回退");
        options.put("flow_id", 0);
        options.put("back_type", 1);

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskRollback(USERNAME, INSTANCE_ID, TASK_ID, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v2/workflow/task/rollback", req.getPath());
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(TASK_ID, req.getData().get("task_id"));
        assertEquals("回退", req.getData().get("comment"));
        assertEquals(0, req.getData().get("flow_id"));
        assertEquals(1, req.getData().get("back_type"));
    }

    @Test
    @DisplayName("test taskTransfer")
    public void taskTransfer() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "转交");

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskTransfer(USERNAME, INSTANCE_ID, TASK_ID, TRANSFER_USERNAME, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/task/transfer", req.getPath());
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(TASK_ID, req.getData().get("task_id"));
        assertEquals(TRANSFER_USERNAME, req.getData().get("transfer_username"));
        assertEquals("转交", req.getData().get("comment"));
    }

    @Test
    @DisplayName("test taskAddSign")
    public void taskAddSign() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "加签");

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskAddSign(USERNAME, INSTANCE_ID, TASK_ID, 0, ADD_SIGN_USERNAMES, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v2/workflow/task/add_sign", req.getPath());
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(TASK_ID, req.getData().get("task_id"));
        assertEquals(0, req.getData().get("add_sign_type"));
        assertEquals(ADD_SIGN_USERNAMES, req.getData().get("add_sign_usernames"));
        assertEquals("加签", req.getData().get("comment"));
    }

    @Test
    @DisplayName("test taskRevoke")
    public void taskRevoke() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "撤回");

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskRevoke(INSTANCE_ID, USERNAME, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v2/workflow/task/revoke", req.getPath());
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals("撤回", req.getData().get("comment"));
    }

    @Test
    @DisplayName("test taskReject")
    public void taskReject() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("comment", "否决");

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.taskReject(INSTANCE_ID, TASK_ID, USERNAME, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/task/reject", req.getPath());
        assertEquals(INSTANCE_ID, req.getData().get("instance_id"));
        assertEquals(TASK_ID, req.getData().get("task_id"));
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals("否决", req.getData().get("comment"));
    }

    @Test
    @DisplayName("test ccList")
    public void ccList() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("limit", 10);

        WorkflowApiClient spyClient = spy(workflowApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.ccList(USERNAME, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/workflow/cc/list", req.getPath());
        assertEquals(USERNAME, req.getData().get("username"));
        assertEquals(10, req.getData().get("limit"));
    }
}
