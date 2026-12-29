package api.platform;

import model.http.ApiClient;
import model.http.HttpRequestParam;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.CORP_USAGE_BASE_PATH;

/**
 * 资源用量相关接口
 */
public class CorpUsageApiClient extends ApiClient {
    private static final String DEFAULT_VERSION = "v1";
    private static final List<String> VALID_VERSION_LIST = Collections.singletonList("v1");

    public CorpUsageApiClient(String apiKey, String host) {
        super(apiKey, host);
        this.setDefaultVersion(DEFAULT_VERSION);
        this.setValidVersionList(VALID_VERSION_LIST);
    }

    @Override
    public String generatePath(String version, String path) {
        return super.getValidVersion(version) + CORP_USAGE_BASE_PATH + path;
    }

    private Map<String, Object> copyOptions(Map<String, Object> options) {
        Map<String, Object> data = new HashMap<>();
        if (options != null) {
            data.putAll(options);
        }
        return data;
    }

    /**
     * 获取平台资源用量统计（v1）
     *
     * @param options - 可选参数
     * @param version - 版本
     * @return 平台资源用量统计
     */
    public Map<String, Object> usageOverview(Map<String, Object> options, String version) throws Exception {
        String path = this.generatePath(version, "overview");
        HttpRequestParam param = new HttpRequestParam(path, copyOptions(options));
        return this.sendPostRequest(param);
    }

    /**
     * 获取应用资源用量统计（v1）
     *
     * @param options - 可选参数，如 skip、limit
     * @param version - 版本
     * @return 应用资源用量统计
     */
    public Map<String, Object> usageAppMetrics(Map<String, Object> options, String version) throws Exception {
        String path = this.generatePath(version, "app_metrics");
        HttpRequestParam param = new HttpRequestParam(path, copyOptions(options));
        return this.sendPostRequest(param);
    }

    /**
     * 获取成员资源用量统计（v1）
     *
     * @param options - 可选参数，如 skip、limit
     * @param version - 版本
     * @return 成员资源用量统计
     */
    public Map<String, Object> usageMemberMetrics(Map<String, Object> options, String version) throws Exception {
        String path = this.generatePath(version, "member_metrics");
        HttpRequestParam param = new HttpRequestParam(path, copyOptions(options));
        return this.sendPostRequest(param);
    }
}
