package model.http;

import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.message.BasicStatusLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import util.LimitUtil;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ApiClient 公共请求层单元测试
 */
public class ApiClientTest {

    private static class DummyApiClient extends ApiClient {
        DummyApiClient() {
            super("test_key", "https://api.jiandaoyun.com/api/");
            this.setDefaultVersion("v5");
            this.setValidVersionList(Collections.singletonList("v5"));
        }

        @Override
        public String generatePath(String version, String path) {
            return super.getValidVersion(version) + "/" + path;
        }
    }

    @Test
    @DisplayName("default limiter is 50 per second")
    public void defaultLimiterIs50PerSecond() {
        assertEquals(1000, LimitUtil.getBucket());
        assertEquals(50, LimitUtil.getLimit());
    }

    @Test
    @DisplayName("default request config has 5s timeout")
    public void defaultRequestConfigHas5sTimeout() {
        RequestConfig config = ApiClient.buildDefaultRequestConfig();
        assertEquals(5000, config.getConnectTimeout());
        assertEquals(5000, config.getConnectionRequestTimeout());
        assertEquals(5000, config.getSocketTimeout());
    }

    @Test
    @DisplayName("handleResponse parses json on 200")
    public void handleResponseParsesJson() throws Exception {
        DummyApiClient client = new DummyApiClient();
        HttpResponse response = new BasicHttpResponse(new BasicStatusLine(HttpVersion.HTTP_1_1, 200, "OK"));
        response.setEntity(new StringEntity("{\"status\":\"success\"}", StandardCharsets.UTF_8));

        Map<String, Object> result = client.handleResponse(response);
        assertEquals("success", result.get("status"));
    }

    @Test
    @DisplayName("handleResponse returns empty map on empty 200 body")
    public void handleResponseReturnsEmptyMapOnEmptyBody() throws Exception {
        DummyApiClient client = new DummyApiClient();
        HttpResponse response = new BasicHttpResponse(new BasicStatusLine(HttpVersion.HTTP_1_1, 200, "OK"));
        response.setEntity(new StringEntity("", StandardCharsets.UTF_8));

        Map<String, Object> result = client.handleResponse(response);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("handleResponse throws APIException on 400 json error")
    public void handleResponseThrowsAPIExceptionOnJsonError() {
        DummyApiClient client = new DummyApiClient();
        HttpResponse response = new BasicHttpResponse(new BasicStatusLine(HttpVersion.HTTP_1_1, 400, "Bad Request"));
        response.setEntity(new StringEntity("{\"code\":8304,\"msg\":\"接口请求频率超限\"}", StandardCharsets.UTF_8));

        APIException ex = assertThrows(APIException.class, () -> client.handleResponse(response));
        assertEquals(400, ex.getStatusCode());
        assertEquals(8304, ex.getCode());
        assertEquals("接口请求频率超限", ex.getMessage());
    }

    @Test
    @DisplayName("handleResponse throws APIException on 502 non-json body")
    public void handleResponseThrowsAPIExceptionOnNonJsonBody() {
        DummyApiClient client = new DummyApiClient();
        HttpResponse response = new BasicHttpResponse(new BasicStatusLine(HttpVersion.HTTP_1_1, 502, "Bad Gateway"));
        response.setEntity(new StringEntity("<html>502 Bad Gateway</html>", StandardCharsets.UTF_8));

        APIException ex = assertThrows(APIException.class, () -> client.handleResponse(response));
        assertEquals(502, ex.getStatusCode());
        assertEquals(0, ex.getCode());
        assertEquals("Bad Gateway", ex.getMessage());
    }
}
