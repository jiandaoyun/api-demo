package api.platform;

import model.http.ApiClient;
import model.http.HttpRequestParam;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.HttpConstant.AUDIT_LOG_BASE_PATH;

/**
 * 审计日志相关接口
 */
public class AuditLogApiClient extends ApiClient {
    private static final String DEFAULT_VERSION = "v1";
    private static final List<String> VALID_VERSION_LIST = Collections.singletonList("v1");

    public AuditLogApiClient(String apiKey, String host) {
        super(apiKey, host);
        this.setDefaultVersion(DEFAULT_VERSION);
        this.setValidVersionList(VALID_VERSION_LIST);
    }

    @Override
    public String generatePath(String version, String path) {
        return super.getValidVersion(version) + AUDIT_LOG_BASE_PATH + path;
    }

    /**
     * 获取审计日志类型定义（v1）
     *
     * @param version - 版本
     * @return 审计日志类型定义
     */
    public Map<String, Object> auditLogDomains(String version) throws Exception {
        String path = this.generatePath(version, "domains");
        HttpRequestParam param = new HttpRequestParam(path, new HashMap<>());
        return this.sendPostRequest(param);
    }

    /**
     * 获取审计日志明细（v1）
     *
     * @param domain    - 日志领域类型
     * @param timeRange - 时间范围，如 {"start": "...", "end": "..."}
     * @param options   - 可选参数，如 limit、cursor
     * @param version   - 版本
     * @return 审计日志明细
     */
    public Map<String, Object> auditLogList(String domain, Map<String, Object> timeRange,
                                            Map<String, Object> options, String version) throws Exception {
        if (StringUtils.isBlank(domain) || timeRange == null) {
            throw new RuntimeException("param lack!");
        }
        String path = this.generatePath(version, "list");
        Map<String, Object> data = new HashMap<>();
        if (options != null) {
            data.putAll(options);
        }
        data.put("domain", domain);
        data.put("time_range", timeRange);
        HttpRequestParam param = new HttpRequestParam(path, data);
        return this.sendPostRequest(param);
    }
}
