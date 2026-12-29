package api.platform;

import constants.HttpConstant;
import model.http.HttpRequestParam;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

/**
 * 审计日志相关接口测试
 */
public class AuditLogApiClientTest {

    private static final AuditLogApiClient auditLogApiClient =
            new AuditLogApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @Test
    @DisplayName("test auditLogDomains")
    public void auditLogDomains() throws Exception {
        AuditLogApiClient spyClient = spy(auditLogApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.auditLogDomains(null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/audit_log/domains", req.getPath());
        assertEquals(new HashMap<String, Object>(), req.getData());
    }

    @Test
    @DisplayName("test auditLogList")
    public void auditLogList() throws Exception {
        Map<String, Object> timeRange = new HashMap<>();
        timeRange.put("start", "2026-12-18T00:00:00.000Z");
        timeRange.put("end", "2026-12-25T00:00:00.000Z");
        Map<String, Object> options = new HashMap<>();
        options.put("limit", 20);

        AuditLogApiClient spyClient = spy(auditLogApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.auditLogList("login", timeRange, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v1/audit_log/list", req.getPath());
        assertEquals("login", req.getData().get("domain"));
        assertEquals(timeRange, req.getData().get("time_range"));
        assertEquals(20, req.getData().get("limit"));
        assertFalse(options.containsKey("domain"));
        assertFalse(options.containsKey("time_range"));
    }
}
