package model.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.StringBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import util.LimitUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class ApiClient {

    public static final int DEFAULT_TIMEOUT_MS = 5000;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * apiKey
     */
    private String apiKey;

    /**
     * 地址
     */
    private String host;

    /**
     * 默认版本
     */
    private String defaultVersion;

    /**
     * 合法版本
     */
    private List<String> validVersionList;

    public ApiClient(String apiKey, String host) {
        this.apiKey = apiKey;
        this.host = host;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getDefaultVersion() {
        return defaultVersion;
    }

    public void setDefaultVersion(String defaultVersion) {
        this.defaultVersion = defaultVersion;
    }

    public List<String> getValidVersionList() {
        return validVersionList;
    }

    public void setValidVersionList(List<String> validVersionList) {
        this.validVersionList = validVersionList;
    }

    /**
     * 生成 path
     *
     * @param version - 版本号
     * @param path    - 路径
     * @return 接口的路径
     */
    public abstract String generatePath(String version, String path);

    /**
     * 获得合法的版本号
     *
     * @param version - 版本号
     * @return 合法的版本号
     */
    public String getValidVersion(String version) {
        if (this.getValidVersionList() != null && this.getValidVersionList().contains(version)) {
            return version;
        }
        return this.getDefaultVersion();
    }

    /**
     * 发送POST请求
     *
     * @param param - 请求参数
     * @return 接口返回参数
     */
    public Map<String, Object> sendPostRequest(HttpRequestParam param) throws Exception {
        if (param == null || StringUtils.isBlank(param.getPath())) {
            throw new RuntimeException("缺失参数！");
        }
        Header[] headers = getHttpHeaders(this.getApiKey());
        String url = this.host + param.getPath();
        HttpPost request = new HttpPost(url);

        // 请求参数
        if (param.getData() != null) {
            HttpEntity entity = new StringEntity(OBJECT_MAPPER.writeValueAsString(param.getData()), StandardCharsets.UTF_8);
            request.setEntity(entity);
        }
        // 设置请求头
        request.setHeaders(headers);
        // 限流阻塞
        LimitUtil.tryBeforeRun();
        // 发送请求并获取返回结果
        try (CloseableHttpClient client = getSSLHttpClient();
             CloseableHttpResponse response = client.execute(request)) {
            return handleResponse(response);
        }
    }

    protected static RequestConfig buildDefaultRequestConfig() {
        return RequestConfig.custom()
                .setConnectTimeout(DEFAULT_TIMEOUT_MS)
                .setConnectionRequestTimeout(DEFAULT_TIMEOUT_MS)
                .setSocketTimeout(DEFAULT_TIMEOUT_MS)
                .build();
    }

    /**
     * 使用默认 HTTPS 证书校验与 5 秒请求超时
     */
    private static CloseableHttpClient getSSLHttpClient() {
        return HttpClients.custom()
                .setDefaultRequestConfig(buildDefaultRequestConfig())
                .build();
    }

    /**
     * 文件上传客户端：恢复默认 HTTPS 证书校验，仅设置连接超时，避免大文件上传触发读超时
     */
    private static CloseableHttpClient getFileUploadHttpClient() {
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(DEFAULT_TIMEOUT_MS)
                .setConnectionRequestTimeout(DEFAULT_TIMEOUT_MS)
                .build();
        return HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build();
    }

    /**
     * 解析 HTTP 响应，非 2xx/3xx 状态码抛出结构化 APIException
     */
    protected Map<String, Object> handleResponse(HttpResponse response) throws Exception {
        int statusCode = response.getStatusLine().getStatusCode();
        String reasonPhrase = response.getStatusLine().getReasonPhrase();
        HttpEntity entity = response.getEntity();
        String body = entity != null ? EntityUtils.toString(entity, StandardCharsets.UTF_8) : "";

        if (statusCode >= 400) {
            throw APIException.fromResponse(statusCode, body, reasonPhrase);
        }
        if (StringUtils.isBlank(body)) {
            return new HashMap<>();
        }
        return OBJECT_MAPPER.readValue(body, new TypeReference<Map<String, Object>>() {
        });
    }

    /**
     * 获取请求头信息
     *
     * @return 请求头信息
     */
    private Header[] getHttpHeaders(String apiKey) {
        List<Header> headerList = new ArrayList<>();
        headerList.add(new BasicHeader("Authorization", "Bearer " + apiKey));
        headerList.add(new BasicHeader("Content-Type", "application/json;charset=utf-8"));
        return headerList.toArray(new Header[headerList.size()]);
    }

    public Map<String, Object> httpPostFile(String url, String token, File file) throws Exception {
        HttpPost httpPost = new HttpPost(url);
        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
        httpPost.addHeader("token", token);
        builder.addBinaryBody("file", file, ContentType.MULTIPART_FORM_DATA, file.getName());
        // 传递 token
        builder.addTextBody("token", token);
        StringBody tokenBody = new StringBody(token, ContentType.MULTIPART_FORM_DATA);
        builder.addPart("token", tokenBody);
        HttpEntity entity = builder.build();
        httpPost.setEntity(entity);
        // 限流阻塞
        LimitUtil.tryBeforeRun();
        // 发送请求并获取返回结果
        try (CloseableHttpClient client = getFileUploadHttpClient();
             CloseableHttpResponse response = client.execute(httpPost)) {
            return handleResponse(response);
        }
    }
}
