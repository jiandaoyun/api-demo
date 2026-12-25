package model.http;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * APIException 单元测试
 */
public class APIExceptionTest {

    @Test
    @DisplayName("standard json error")
    public void standardJsonError() {
        APIException err = APIException.fromResponse(400, "{\"code\":8304,\"msg\":\"接口请求频率超限\"}", "Bad Request");
        assertTrue(err instanceof RuntimeException);
        assertEquals(400, err.getStatusCode());
        assertEquals(8304, err.getCode());
        assertEquals("接口请求频率超限", err.getMessage());
    }

    @Test
    @DisplayName("non-json body falls back to code 0 and status text")
    public void nonJsonBodyFallsBackToStatusText() {
        APIException err = APIException.fromResponse(502, "<html>502 Bad Gateway</html>", null);
        assertEquals(502, err.getStatusCode());
        assertEquals(0, err.getCode());
        assertEquals("Bad Gateway", err.getMessage());
    }
}
