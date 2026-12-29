package api.arch;

import model.http.ApiClient;
import model.http.HttpRequestParam;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.EXTERNAL_MEMBER_BASE_PATH;

/**
 * 外部用户相关接口
 */
public class ExternalMemberApiClient extends ApiClient {
    private static final String DEFAULT_VERSION = "v6";
    private static final List<String> VALID_VERSION_LIST = Collections.singletonList("v6");

    public ExternalMemberApiClient(String apiKey, String host) {
        super(apiKey, host);
        this.setDefaultVersion(DEFAULT_VERSION);
        this.setValidVersionList(VALID_VERSION_LIST);
    }

    @Override
    public String generatePath(String version, String path) {
        return super.getValidVersion(version) + EXTERNAL_MEMBER_BASE_PATH + path;
    }

    /**
     * 获取外部用户信息（v6）
     *
     * @param username - 外部用户编号
     * @param version  - 版本
     * @return 外部用户信息
     */
    public Map<String, Object> userInfo(String username, String version) throws Exception {
        if (StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "get");
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 修改外部用户（v6）
     *
     * @param username - 外部用户编号
     * @param options  - 可选参数，如 name、roles
     * @param version  - 版本
     * @return 更新后的外部用户信息
     */
    public Map<String, Object> userUpdate(String username, Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "update");
        Map<String, Object> data = new HashMap<>();
        if (options != null) {
            data.putAll(options);
        }
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 删除外部用户（v6）
     *
     * @param username - 外部用户编号
     * @param version  - 版本
     * @return status
     */
    public Map<String, Object> userDelete(String username, String version) throws Exception {
        if (StringUtils.isBlank(username)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "delete");
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }

    /**
     * 批量删除外部用户（v6）
     *
     * @param usernames - 外部用户编号列表
     * @param version   - 版本
     * @return status
     */
    public Map<String, Object> userBatchDelete(List<String> usernames, String version) throws Exception {
        if (CollectionUtils.isEmpty(usernames)) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "batch_delete");
        Map<String, Object> data = new HashMap<>();
        data.put("usernames", usernames);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }
}
