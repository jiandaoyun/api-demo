package api.arch;

import constants.HttpConstant;
import model.http.HttpRequestParam;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

/**
 * 外部用户相关接口测试
 */
public class ExternalMemberApiClientTest {

    private static final String EXTERNAL_USERNAME = "external_user_001";
    private static final ExternalMemberApiClient externalMemberApiClient =
            new ExternalMemberApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @Test
    @DisplayName("test userInfo")
    public void userInfo() throws Exception {
        ExternalMemberApiClient spyClient = spy(externalMemberApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.userInfo(EXTERNAL_USERNAME, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v6/corp/external/user/get", req.getPath());
        assertEquals(EXTERNAL_USERNAME, req.getData().get("username"));
    }

    @Test
    @DisplayName("test userUpdate")
    public void userUpdate() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("name", "外部小简");
        options.put("roles", Collections.singletonList(101));

        ExternalMemberApiClient spyClient = spy(externalMemberApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.userUpdate(EXTERNAL_USERNAME, options, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v6/corp/external/user/update", req.getPath());
        assertEquals(EXTERNAL_USERNAME, req.getData().get("username"));
        assertEquals("外部小简", req.getData().get("name"));
        assertEquals(Collections.singletonList(101), req.getData().get("roles"));
        assertFalse(options.containsKey("username"));
    }

    @Test
    @DisplayName("test userDelete")
    public void userDelete() throws Exception {
        ExternalMemberApiClient spyClient = spy(externalMemberApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.userDelete(EXTERNAL_USERNAME, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v6/corp/external/user/delete", req.getPath());
        assertEquals(EXTERNAL_USERNAME, req.getData().get("username"));
    }

    @Test
    @DisplayName("test userBatchDelete")
    public void userBatchDelete() throws Exception {
        List<String> usernames = Arrays.asList(EXTERNAL_USERNAME, "external_user_002");
        ExternalMemberApiClient spyClient = spy(externalMemberApiClient);
        ArgumentCaptor<HttpRequestParam> captor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(captor.capture());

        spyClient.userBatchDelete(usernames, null);
        HttpRequestParam req = captor.getValue();

        assertEquals("v6/corp/external/user/batch_delete", req.getPath());
        assertEquals(usernames, req.getData().get("usernames"));
    }
}
