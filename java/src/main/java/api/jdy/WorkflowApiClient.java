package api.jdy;

import model.http.ApiClient;
import model.http.HttpRequestParam;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.WORKFLOW_BASE_PATH;

/**
 * 流程相关接口
 */
public class WorkflowApiClient extends ApiClient {

    private static final String DEFAULT_VERSION = "v1";
    private static final List<String> VALID_VERSION_LIST = Collections.singletonList("v1");

    public WorkflowApiClient(String apiKey, String host) {
        super(apiKey, host);
        this.setDefaultVersion(DEFAULT_VERSION);
        this.setValidVersionList(VALID_VERSION_LIST);
    }

    @Override
    public String generatePath(String version, String path) {
        return super.getValidVersion(version) + WORKFLOW_BASE_PATH + path;
    }

    private Map<String, Object> buildPayload(Map<String, Object> options) {
        Map<String, Object> data = new HashMap<>();
        if (options != null) {
            data.putAll(options);
        }
        return data;
    }

    /**
     * 查询流程实例审批意见（v1）
     *
     * @param appId   - 应用 Id
     * @param entryId - 表单 Id
     * @param dataId  - 数据 Id
     * @param options - 可选参数，如 skip
     * @param version - 版本
     * @return 审批意见列表
     */
    public Map<String, Object> approvalComments(String appId, String entryId, String dataId,
                                                Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(appId) || StringUtils.isBlank(entryId) || StringUtils.isBlank(dataId)) {
            throw new RuntimeException("param lack!");
        }
        String path = super.getValidVersion(version)
                + "/app/" + appId + "/entry/" + entryId + "/data/" + dataId + "/approval_comments";
        HttpRequestParam param = new HttpRequestParam(path, buildPayload(options));
        return this.sendPostRequest(param);
    }

    /**
     * 查询流程实例信息（v6）
     *
     * @param instanceId - 流程实例 Id
     * @param options    - 可选参数，如 tasks_type
     * @param version    - 版本（仅支持 v6）
     * @return 流程实例信息
     */
    public Map<String, Object> instanceGet(String instanceId, Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(instanceId)) {
            throw new RuntimeException("param lack!");
        }
        String path = "v6" + WORKFLOW_BASE_PATH + "instance/get";
        Map<String, Object> data = buildPayload(options);
        data.put("instance_id", instanceId);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 查询流程日志（v1）
     *
     * @param instanceId - 流程实例 Id
     * @param types      - 日志类型列表
     * @param options    - 可选参数
     * @param version    - 版本
     * @return 流程日志列表
     */
    public Map<String, Object> instanceLogs(String instanceId, List<String> types,
                                            Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(instanceId) || types == null) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "instance/logs");
        Map<String, Object> data = buildPayload(options);
        data.put("instance_id", instanceId);
        data.put("types", types);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 结束流程实例（v1）
     *
     * @param instanceId - 流程实例 Id
     * @param version    - 版本
     * @return status
     */
    public Map<String, Object> instanceClose(String instanceId, String version) throws Exception {
        if (StringUtils.isBlank(instanceId)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "instance/close");
        Map<String, Object> data = new HashMap<>();
        data.put("instance_id", instanceId);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 激活流程实例（v1）
     *
     * @param instanceId - 流程实例 Id
     * @param flowId     - 流程节点 Id
     * @param version    - 版本
     * @return status
     */
    public Map<String, Object> instanceActivate(String instanceId, int flowId, String version) throws Exception {
        if (StringUtils.isBlank(instanceId)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "instance/activate");
        Map<String, Object> data = new HashMap<>();
        data.put("instance_id", instanceId);
        data.put("flow_id", flowId);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 查询我的待办（v6）
     *
     * @param username - 成员编号
     * @param options  - 可选参数，如 limit、task_id（上一页末条待办的 task_id）
     * @param version  - 版本（仅支持 v6）
     * @return 待办列表
     */
    public Map<String, Object> taskList(String username, Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = "v6" + WORKFLOW_BASE_PATH + "task/list";
        Map<String, Object> data = buildPayload(options);
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 流程待办提交（v1）
     *
     * @param username   - 处理人成员编号
     * @param instanceId - 流程实例 Id
     * @param taskId     - 待办任务 Id
     * @param options    - 可选参数，如 comment
     * @param version    - 版本
     * @return status
     */
    public Map<String, Object> taskApprove(String username, String instanceId, String taskId,
                                           Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username) || StringUtils.isBlank(instanceId) || StringUtils.isBlank(taskId)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "task/approve");
        Map<String, Object> data = buildPayload(options);
        data.put("username", username);
        data.put("instance_id", instanceId);
        data.put("task_id", taskId);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 流程待办回退（v2）
     *
     * @param username   - 处理人成员编号
     * @param instanceId - 流程实例 Id
     * @param taskId     - 待办任务 Id
     * @param options    - 可选参数，如 comment、flow_id、back_type
     * @param version    - 版本（仅支持 v2）
     * @return status
     */
    public Map<String, Object> taskRollback(String username, String instanceId, String taskId,
                                            Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username) || StringUtils.isBlank(instanceId) || StringUtils.isBlank(taskId)) {
            throw new RuntimeException("param lack!");
        }
        String path = "v2" + WORKFLOW_BASE_PATH + "task/rollback";
        Map<String, Object> data = buildPayload(options);
        data.put("username", username);
        data.put("instance_id", instanceId);
        data.put("task_id", taskId);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 流程待办转交（v1）
     *
     * @param username         - 处理人成员编号
     * @param instanceId       - 流程实例 Id
     * @param taskId           - 待办任务 Id
     * @param transferUsername - 转交目标成员编号
     * @param options          - 可选参数，如 comment
     * @param version          - 版本
     * @return status
     */
    public Map<String, Object> taskTransfer(String username, String instanceId, String taskId,
                                            String transferUsername, Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username) || StringUtils.isBlank(instanceId)
                || StringUtils.isBlank(taskId) || StringUtils.isBlank(transferUsername)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "task/transfer");
        Map<String, Object> data = buildPayload(options);
        data.put("username", username);
        data.put("instance_id", instanceId);
        data.put("task_id", taskId);
        data.put("transfer_username", transferUsername);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 流程待办加签（v2）
     *
     * @param username         - 处理人成员编号
     * @param instanceId       - 流程实例 Id
     * @param taskId           - 待办任务 Id
     * @param addSignType      - 加签类型
     * @param addSignUsernames - 加签成员编号列表
     * @param options          - 可选参数，如 comment
     * @param version          - 版本（仅支持 v2）
     * @return status
     */
    public Map<String, Object> taskAddSign(String username, String instanceId, String taskId,
                                           int addSignType, List<String> addSignUsernames,
                                           Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username) || StringUtils.isBlank(instanceId)
                || StringUtils.isBlank(taskId) || CollectionUtils.isEmpty(addSignUsernames)) {
            throw new RuntimeException("param lack!");
        }
        String path = "v2" + WORKFLOW_BASE_PATH + "task/add_sign";
        Map<String, Object> data = buildPayload(options);
        data.put("username", username);
        data.put("instance_id", instanceId);
        data.put("task_id", taskId);
        data.put("add_sign_type", addSignType);
        data.put("add_sign_usernames", addSignUsernames);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 流程待办撤回（v2）
     *
     * @param instanceId - 流程实例 Id
     * @param username   - 操作人成员编号
     * @param options    - 可选参数，如 task_id、comment
     * @param version    - 版本（仅支持 v2）
     * @return status
     */
    public Map<String, Object> taskRevoke(String instanceId, String username,
                                          Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(instanceId) || StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = "v2" + WORKFLOW_BASE_PATH + "task/revoke";
        Map<String, Object> data = buildPayload(options);
        data.put("instance_id", instanceId);
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 流程待办否决（v1）
     *
     * @param instanceId - 流程实例 Id
     * @param taskId     - 待办任务 Id
     * @param username   - 处理人成员编号
     * @param options    - 可选参数，如 comment
     * @param version    - 版本
     * @return status
     */
    public Map<String, Object> taskReject(String instanceId, String taskId, String username,
                                          Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(instanceId) || StringUtils.isBlank(taskId) || StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "task/reject");
        Map<String, Object> data = buildPayload(options);
        data.put("instance_id", instanceId);
        data.put("task_id", taskId);
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 查询抄送列表（v1）
     *
     * @param username - 成员编号
     * @param options  - 可选参数，如 skip、limit
     * @param version  - 版本
     * @return 抄送列表
     */
    public Map<String, Object> ccList(String username, Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "cc/list");
        Map<String, Object> data = buildPayload(options);
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }
}
