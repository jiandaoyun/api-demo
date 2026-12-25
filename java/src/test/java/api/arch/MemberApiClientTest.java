package api.arch;

import constants.HttpConstant;
import model.http.HttpRequestParam;
import model.user.UserCreateParam;
import model.user.UserUpdateParam;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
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
 * 成员相关接口测试
 */
public class MemberApiClientTest {
    private static final Long DEPT_NO = 3000000000L;
    private static final String NAME = "name";
    private static final String USER_NAME = "user_name";
    private static final MemberApiClient memberApiClient = new MemberApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @Test
    @DisplayName("test userImport")
    public void userImport() throws Exception {
        // 批量的话 三个参数必传
        List<UserCreateParam> paramList = new ArrayList<>();
        UserCreateParam createParam1 = new UserCreateParam(NAME + "1", USER_NAME + "1");
        createParam1.setDepartments(Collections.singletonList(DEPT_NO));
        paramList.add(createParam1);
        UserCreateParam createParam2 = new UserCreateParam(NAME + "2", USER_NAME + "2");
        createParam2.setDepartments(Collections.singletonList(DEPT_NO));
        paramList.add(createParam2);

        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userImport(paramList, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/import", httpRequestParam.getPath());
        assertEquals(Arrays.asList(createParam1, createParam2), httpRequestParam.getData().get("users"));

        spyClient.userImport(paramList, "v5");
        assertEquals("v5/corp/user/import", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test userBatchDelete")
    public void userBatchDelete() throws Exception {
        List<String> userNameList = Arrays.asList(USER_NAME + "1", USER_NAME + "2");
        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userBatchDelete(userNameList, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/batch_delete", httpRequestParam.getPath());
        assertEquals(userNameList, httpRequestParam.getData().get("usernames"));
    }

    @Test
    @DisplayName("test userDelete")
    public void userDelete() throws Exception {
        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userDelete(USER_NAME, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/delete", httpRequestParam.getPath());
        assertEquals(USER_NAME, httpRequestParam.getData().get("username"));
    }

    @Test
    @DisplayName("test userUpdate")
    public void userUpdate() throws Exception {
        UserUpdateParam param = new UserUpdateParam(NAME + "_update", USER_NAME);
        param.setDepartmentList(Collections.singletonList(DEPT_NO));
        Map<String, Object> ext = new HashMap<>();
        ext.put("_widget_1", "val");
        param.setExt(ext);

        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userUpdate(param, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/update", httpRequestParam.getPath());
        assertEquals(NAME + "_update", httpRequestParam.getData().get("name"));
        assertEquals(Collections.singletonList(DEPT_NO), httpRequestParam.getData().get("departments"));
        assertEquals(USER_NAME, httpRequestParam.getData().get("username"));
        assertEquals(ext, httpRequestParam.getData().get("ext"));

        // 集成模式仅更新 ext 时，未设置的 name / departments 不应出现在请求体中
        UserUpdateParam extOnlyParam = new UserUpdateParam(null, USER_NAME);
        extOnlyParam.setExt(ext);
        spyClient.userUpdate(extOnlyParam, null);
        HttpRequestParam extOnlyReq = argumentCaptor.getValue();
        assertEquals("v6/corp/user/update", extOnlyReq.getPath());
        assertEquals(USER_NAME, extOnlyReq.getData().get("username"));
        assertEquals(ext, extOnlyReq.getData().get("ext"));
        assertFalse(extOnlyReq.getData().containsKey("name"));
        assertFalse(extOnlyReq.getData().containsKey("departments"));
    }

    @Test
    @DisplayName("test userCreate")
    public void userCreate() throws Exception {
        UserCreateParam param = new UserCreateParam(NAME, USER_NAME);
        param.setDepartments(Collections.singletonList(DEPT_NO));

        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userCreate(param, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/create", httpRequestParam.getPath());
        assertEquals(NAME, httpRequestParam.getData().get("name"));
        assertEquals(Collections.singletonList(DEPT_NO), httpRequestParam.getData().get("departments"));
        assertEquals(USER_NAME, httpRequestParam.getData().get("username"));

        spyClient.userCreate(param, "v5");
        assertEquals("v5/corp/user/create", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test userInfo")
    public void userInfo() throws Exception {
        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userInfo(USER_NAME, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/get", httpRequestParam.getPath());
        assertEquals(USER_NAME, httpRequestParam.getData().get("username"));

        spyClient.userInfo(USER_NAME, "v5");
        assertEquals("v5/corp/user/get", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test userFieldList")
    public void userFieldList() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("locale", "zh_cn");

        MemberApiClient spyClient = spy(memberApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.userFieldList(options, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/user/field/list", httpRequestParam.getPath());
        assertEquals("zh_cn", httpRequestParam.getData().get("locale"));
    }
}
