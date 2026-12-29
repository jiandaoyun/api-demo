package api.arch;

import constants.HttpConstant;
import model.dept.DeptCreateParam;
import model.http.HttpRequestParam;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

/**
 * 部门相关接口测试
 */
public class DeptApiClientTest {
    private static final Long DEPT_NO = 3000000000L;
    private static final Long PARENT_NO = 1L;
    private static final String DEPT_NAME = "Java_v6_";
    private static final DeptApiClient deptApiClient = new DeptApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @Test
    @DisplayName("test departmentImport")
    public void departmentImport() throws Exception {
        // name 和 dept_no 必传
        List<DeptCreateParam> paramList = new ArrayList<>();
        DeptCreateParam deptOne = new DeptCreateParam(DEPT_NAME + "one");
        deptOne.setDept_no(DEPT_NO + 100);
        deptOne.setParent_no(PARENT_NO);
        paramList.add(deptOne);
        DeptCreateParam deptTwo = new DeptCreateParam(DEPT_NAME + "two");
        deptTwo.setDept_no(DEPT_NO + 200);
        deptTwo.setParent_no(PARENT_NO);
        paramList.add(deptTwo);

        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.departmentImport(paramList, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v5/corp/department/import", httpRequestParam.getPath());
        assertEquals(Arrays.asList(deptOne, deptTwo), httpRequestParam.getData().get("departments"));

        spyClient.departmentImport(paramList, "v6");
        assertEquals("v5/corp/department/import", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test deptByIntegrateId")
    public void deptByIntegrateId() throws Exception {
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptByIntegrateId("58335612", null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/department/dept_no/get", httpRequestParam.getPath());
        assertEquals("58335612", httpRequestParam.getData().get("integrate_id"));

        spyClient.deptByIntegrateId("58335612", "v5");
        assertEquals("v5/corp/department/dept_no/get", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test deptDelete")
    public void deptDelete() throws Exception {
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptDelete(DEPT_NO, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v5/corp/department/delete", httpRequestParam.getPath());
        assertEquals(DEPT_NO, httpRequestParam.getData().get("dept_no"));

        spyClient.deptDelete(DEPT_NO, "v6");
        assertEquals("v5/corp/department/delete", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test deptUpdate")
    public void deptUpdate() throws Exception {
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptUpdate(DEPT_NO, DEPT_NAME + DEPT_NO + "_update", null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/department/update", httpRequestParam.getPath());
        assertEquals(DEPT_NO, httpRequestParam.getData().get("dept_no"));
        assertEquals(DEPT_NAME + DEPT_NO + "_update", httpRequestParam.getData().get("name"));

        Map<String, Object> options = new HashMap<>();
        options.put("name", DEPT_NAME + "options");
        options.put("parent_no", PARENT_NO);
        spyClient.deptUpdate(DEPT_NO, options, "v5");
        HttpRequestParam optionsReq = argumentCaptor.getValue();
        assertEquals("v5/corp/department/update", optionsReq.getPath());
        assertEquals(DEPT_NO, optionsReq.getData().get("dept_no"));
        assertEquals(DEPT_NAME + "options", optionsReq.getData().get("name"));
        assertEquals(PARENT_NO, optionsReq.getData().get("parent_no"));
        assertFalse(options.containsKey("dept_no"));
    }

    @Test
    @DisplayName("test deptList")
    public void deptList() throws Exception {
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptList(PARENT_NO, false, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/department/list", httpRequestParam.getPath());
        assertEquals(PARENT_NO, httpRequestParam.getData().get("dept_no"));
        assertEquals(false, httpRequestParam.getData().get("has_child"));

        spyClient.deptList(PARENT_NO, false, "v5");
        assertEquals("v5/corp/department/list", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test deptCreate")
    public void deptCreate() throws Exception {
        DeptCreateParam param = new DeptCreateParam(DEPT_NAME + DEPT_NO);
        param.setDept_no(DEPT_NO);
        param.setParent_no(PARENT_NO);

        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptCreate(param, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/department/create", httpRequestParam.getPath());
        assertEquals(PARENT_NO, httpRequestParam.getData().get("parent_no"));
        assertEquals(DEPT_NO, httpRequestParam.getData().get("dept_no"));
        assertEquals(DEPT_NAME + DEPT_NO, httpRequestParam.getData().get("name"));

        spyClient.deptCreate(param, "v5");
        assertEquals("v5/corp/department/create", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test deptMemberList")
    public void deptMemberList() throws Exception {
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptMemberList(DEPT_NO, true, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v5/corp/department/user/list", httpRequestParam.getPath());
        assertEquals(DEPT_NO, httpRequestParam.getData().get("dept_no"));
        assertEquals(true, httpRequestParam.getData().get("has_child"));

        spyClient.deptMemberList(DEPT_NO, true, "v6");
        assertEquals("v5/corp/department/user/list", argumentCaptor.getValue().getPath());
    }

    @Test
    @DisplayName("test deptManagerGet")
    public void deptManagerGet() throws Exception {
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptManagerGet(DEPT_NO, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/department/manager/get", httpRequestParam.getPath());
        assertEquals(DEPT_NO, httpRequestParam.getData().get("dept_no"));
    }

    @Test
    @DisplayName("test deptManagerUpdate")
    public void deptManagerUpdate() throws Exception {
        List<String> managers = Arrays.asList("manager_1", "manager_2");
        DeptApiClient spyClient = spy(deptApiClient);
        ArgumentCaptor<HttpRequestParam> argumentCaptor = ArgumentCaptor.forClass(HttpRequestParam.class);
        doReturn(null).when(spyClient).sendPostRequest(argumentCaptor.capture());
        spyClient.deptManagerUpdate(DEPT_NO, managers, null);
        HttpRequestParam httpRequestParam = argumentCaptor.getValue();

        assertEquals("v6/corp/department/manager/update", httpRequestParam.getPath());
        assertEquals(DEPT_NO, httpRequestParam.getData().get("dept_no"));
        assertEquals(managers, httpRequestParam.getData().get("managers"));
    }
}
