package api.arch;

import model.dept.DeptCreateParam;
import model.http.ApiClient;
import model.http.HttpRequestParam;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.DEPT_BASE_PATH;

/**
 * 部门相关接口
 */
public class DeptApiClient extends ApiClient {
    private static final String DEFAULT_VERSION = "v6";
    private static final List<String> VALID_VERSION_LIST = Arrays.asList("v5", "v6");

    public DeptApiClient(String apiKey, String host) {
        super(apiKey, host);
        this.setDefaultVersion(DEFAULT_VERSION);
        this.setValidVersionList(VALID_VERSION_LIST);
    }

    @Override
    public String generatePath(String version, String path) {
        return super.getValidVersion(version) + DEPT_BASE_PATH + path;
    }

    /**
     * 获取部门编号对应部门列表 （递归）（v5 / v6，默认 v6）
     *
     * @param deptNo   - 部门编号
     * @param hasChild - 是否查子部门
     * @param version  - 版本
     * @return 部门信息
     */
    public Map<String, Object> deptList(Long deptNo, Boolean hasChild, String version) throws Exception {
        if (deptNo == null) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "list");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("has_child", hasChild);
        data.put("dept_no", deptNo);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 创建部门（v5 / v6，默认 v6）
     *
     * @param param   - 部门信息
     * @param version - 版本
     * @return 部门信息
     */
    public Map<String, Object> deptCreate(DeptCreateParam param, String version) throws Exception {
        if (param == null || !param.isValid()) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "create");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("name", param.getName());
        if (param.getDept_no() != null) {
            data.put("dept_no", param.getDept_no());
        }
        if (param.getParent_no() != null) {
            data.put("parent_no", param.getParent_no());
        }
        HttpRequestParam httpRequestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(httpRequestParam);
    }

    /**
     * 根据部门编号 更新部门名称（v5 / v6，默认 v6）
     *
     * @param deptNo  - 部门编号
     * @param name    - 名称
     * @param version - 版本
     * @return 更新后的部门信息
     */
    public Map<String, Object> deptUpdate(Long deptNo, String name, String version) throws Exception {
        if (deptNo == null || StringUtils.isBlank(name)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "update");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("dept_no", deptNo);
        HttpRequestParam httpRequestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(httpRequestParam);
    }

    /**
     * 根据部门编号 更新部门（v5 / v6，默认 v6）
     *
     * @param deptNo  - 部门编号
     * @param options - 可选参数，如 name、parent_no、seq
     * @param version - 版本
     * @return 更新后的部门信息
     */
    public Map<String, Object> deptUpdate(Long deptNo, Map<String, Object> options, String version) throws Exception {
        if (deptNo == null) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "update");
        Map<String, Object> data = new HashMap<>();
        if (options != null) {
            data.putAll(options);
        }
        data.put("dept_no", deptNo);
        HttpRequestParam httpRequestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(httpRequestParam);
    }

    /**
     * 根据部门编号 删除部门（v5）
     *
     * @param deptNo  - 部门编号
     * @param version - 版本（仅支持 v5）
     * @return status
     */
    public Map<String, Object> deptDelete(Long deptNo, String version) throws Exception {
        if (deptNo == null) {
            throw new RuntimeException("param lack!");
        }
        String path = "v5" + DEPT_BASE_PATH + "delete";
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("dept_no", deptNo);
        HttpRequestParam httpRequestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(httpRequestParam);
    }

    /**
     * 根据集成模式通讯录的部门ID获取部门编号（v5 / v6，默认 v6）
     *
     * @param integrateId - 第三方平台的通讯录部门的ID
     * @param version     - 版本
     * @return 部门编号
     */
    public Map<String, Object> deptByIntegrateId(String integrateId, String version) throws Exception {
        if (StringUtils.isBlank(integrateId)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "dept_no/get");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("integrate_id", integrateId);
        HttpRequestParam httpRequestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(httpRequestParam);
    }

    /**
     * 全量导入部门（v5）
     *
     * @param paramList - 部门参数列表
     * @param version   - 版本（仅支持 v5）
     * @return status
     */
    public Map<String, Object> departmentImport(List<DeptCreateParam> paramList, String version) throws Exception {
        if (CollectionUtils.isEmpty(paramList)) {
            throw new RuntimeException("param lack!");
        }
        String path = "v5" + DEPT_BASE_PATH + "import";
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("departments", paramList);
        HttpRequestParam httpRequestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(httpRequestParam);
    }

    /**
     * 获取部门成员（递归）（v5）
     *
     * @param deptNo   - 部门编号
     * @param hasChild - 是否查子部门
     * @param version  - 版本（仅支持 v5）
     * @return 部门成员信息
     */
    public Map<String, Object> deptMemberList(Long deptNo, Boolean hasChild, String version) throws Exception {
        if (deptNo == null || hasChild == null) {
            throw new RuntimeException("param lack!");
        }
        String path = "v5" + DEPT_BASE_PATH + "user/list";
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("has_child", hasChild);
        data.put("dept_no", deptNo);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 获取部门主管列表（v6）
     *
     * @param deptNo  - 部门编号
     * @param version - 版本（仅支持 v6）
     * @return 部门主管列表
     */
    public Map<String, Object> deptManagerGet(Long deptNo, String version) throws Exception {
        if (deptNo == null) {
            throw new RuntimeException("param lack!");
        }
        String path = "v6" + DEPT_BASE_PATH + "manager/get";
        Map<String, Object> data = new HashMap<>();
        data.put("dept_no", deptNo);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 设置部门主管（v6）
     *
     * @param deptNo   - 部门编号
     * @param managers - 部门主管成员编号列表
     * @param version  - 版本（仅支持 v6）
     * @return 部门主管列表
     */
    public Map<String, Object> deptManagerUpdate(Long deptNo, List<String> managers, String version) throws Exception {
        if (deptNo == null || managers == null) {
            throw new RuntimeException("param lack!");
        }
        String path = "v6" + DEPT_BASE_PATH + "manager/update";
        Map<String, Object> data = new HashMap<>();
        data.put("dept_no", deptNo);
        data.put("managers", managers);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }
}
