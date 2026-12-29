package api.arch;

import model.http.ApiClient;
import model.http.HttpRequestParam;
import model.user.UserCreateParam;
import model.user.UserUpdateParam;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.MEMBER_BASE_PATH;

/**
 * 成员相关接口
 */
public class MemberApiClient extends ApiClient {
    private static final String DEFAULT_VERSION = "v6";
    private static final List<String> VALID_VERSION_LIST = Arrays.asList("v5", "v6");

    public MemberApiClient(String apiKey, String host) {
        super(apiKey, host);
        this.setDefaultVersion(DEFAULT_VERSION);
        this.setValidVersionList(VALID_VERSION_LIST);
    }

    @Override
    public String generatePath(String version, String path) {
        return super.getValidVersion(version) + MEMBER_BASE_PATH + path;
    }

    /**
     * 创建成员（v5 / v6，默认 v6）
     *
     * @param param   - 成员信息
     * @param version - 版本
     * @return 成员信息
     */
    public Map<String, Object> userCreate(UserCreateParam param, String version) throws Exception {
        if (param == null || !param.isValid()) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "create");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("name", param.getName());
        data.put("username", param.getUsername());
        if (param.getDepartments() != null) {
            data.put("departments", param.getDepartments());
        }
        if (param.getExt() != null) {
            data.put("ext", param.getExt());
        }
        HttpRequestParam requestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(requestParam);
    }

    /**
     * 根据成员名称 获取成员（v5 / v6，默认 v6）
     *
     * @param userName - 成员名称
     * @param version  - 版本
     * @return 成员信息
     */
    public Map<String, Object> userInfo(String userName, String version) throws Exception {
        if (StringUtils.isBlank(userName)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "get");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("username", userName);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 更新成员（v5 / v6，默认 v6）
     *
     * @param updateParam - 更新的成员信息（未设置的可选字段不会发送）
     * @param version     - 版本
     * @return 更新后的成员信息
     */
    public Map<String, Object> userUpdate(UserUpdateParam updateParam, String version) throws Exception {
        if (updateParam == null || !updateParam.isValid()) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "update");
        // 请求参数：省略未设置的可选字段，兼容集成模式仅更新 ext 的场景
        Map<String, Object> data = new HashMap<>();
        data.put("username", updateParam.getUserName());
        if (updateParam.getName() != null) {
            data.put("name", updateParam.getName());
        }
        if (updateParam.getDepartmentList() != null) {
            data.put("departments", updateParam.getDepartmentList());
        }
        if (updateParam.getExt() != null) {
            data.put("ext", updateParam.getExt());
        }
        HttpRequestParam requestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(requestParam);
    }

    /**
     * 成员删除（v5 / v6，默认 v6）
     *
     * @param userName - 成员名称
     * @param version  - 版本
     * @return status
     */
    public Map<String, Object> userDelete(String userName, String version) throws Exception {
        if (StringUtils.isBlank(userName)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "delete");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("username", userName);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 批量删除成员（v5 / v6，默认 v6）
     *
     * @param userNameList - 待删除的用户名称列表
     * @param version      - 版本
     * @return status
     */
    public Map<String, Object> userBatchDelete(List<String> userNameList, String version) throws Exception {
        if (CollectionUtils.isEmpty(userNameList)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "batch_delete");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("usernames", userNameList);
        HttpRequestParam requestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(requestParam);
    }

    /**
     * 批量导入成员（v5 / v6，默认 v6）
     *
     * @param userNameList - 导入的成员列表
     * @param version      - 版本
     * @return status
     */
    public Map<String, Object> userImport(List<UserCreateParam> userNameList, String version) throws Exception {
        if (CollectionUtils.isEmpty(userNameList)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "import");
        // 请求参数
        Map<String, Object> data = new HashMap<>();
        data.put("users", userNameList);
        HttpRequestParam requestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(requestParam);
    }

    /**
     * 获取自定义字段列表（v6）
     *
     * @param options - 可选参数
     * @param version - 版本（仅支持 v6）
     * @return 自定义字段列表
     */
    public Map<String, Object> userFieldList(Map<String, Object> options, String version) throws Exception {
        String path = "v6" + MEMBER_BASE_PATH + "field/list";
        Map<String, Object> data = new HashMap<>();
        if (options != null) {
            data.putAll(options);
        }
        HttpRequestParam requestParam = new HttpRequestParam(path, data);
        return this.sendPostRequest(requestParam);
    }
}
