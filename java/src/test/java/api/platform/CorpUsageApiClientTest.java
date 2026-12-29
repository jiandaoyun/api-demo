package api.platform;

import constants.HttpConstant;
import model.http.HttpRequestParam;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

/**
 * 资源用量相关接口测试
 */
public class CorpUsageApiClientTest {

    private static final CorpUsageApiClient corpUsageApiClient =
            new CorpUsageApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @Test
    @DisplayName("test usageOverview")
    public void usageOverview() throws Exception {
        CorpUsageApiClient spyClient = spy(corpUsageApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.usageOverview(null, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/corp_usage/overview", req.getPath());
        assertEquals(new HashMap<String, Object>(), req.getData());
    }

    @Test
    @DisplayName("test usageAppMetrics")
    public void usageAppMetrics() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("skip", 0);
        options.put("limit", 20);

        CorpUsageApiClient spyClient = spy(corpUsageApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.usageAppMetrics(options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/corp_usage/app_metrics", req.getPath());
        assertEquals(0, req.getData().get("skip"));
        assertEquals(20, req.getData().get("limit"));
        assertNotSame(options, req.getData());
    }

    @Test
    @DisplayName("test usageMemberMetrics")
    public void usageMemberMetrics() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("skip", 0);
        options.put("limit", 20);

        CorpUsageApiClient spyClient = spy(corpUsageApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.usageMemberMetrics(options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/corp_usage/member_metrics", req.getPath());
        assertEquals(0, req.getData().get("skip"));
        assertEquals(20, req.getData().get("limit"));
        assertNotSame(options, req.getData());
    }
}
