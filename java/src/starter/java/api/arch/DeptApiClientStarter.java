package api.arch;

import constants.HttpConstant;
import model.dept.DeptCreateParam;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 部门相关接口启动器
 */
public class DeptApiClientStarter {

    private static final Long DEPT_NO = 10015L;

    private static final Long PARENT_NO = 1L;

    private static final String DEPT_NAME = "Java_v6_";

    // 以下两项依赖特定企业模式或会产生全量覆盖影响，默认留空跳过，按需配置后再运行：
    // 1. INTEGRATE_ID：仅集成模式通讯录支持，请填写钉钉、企业微信等第三方平台的真实部门 ID（与简道云部门编号 DEPT_NO 不同）
    // 2. IMPORT_DEPARTMENTS：全量导入部门会以 dept_no 为主键覆盖企业部门树，请在测试专用企业配置完整部门列表后再开启
    private static final String INTEGRATE_ID = "";
    private static final List<DeptCreateParam> IMPORT_DEPARTMENTS = Collections.emptyList();

    private static final DeptApiClient deptApiClient = new DeptApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    public static void main(String[] args) throws Exception {
        // 创建部门
        deptCreate();
        // 根据deptNo查询部门信息
        deptList();
        // 更新部门
        deptUpdate();
        // 获取部门主管列表
        deptManagerGet();
        // 设置部门主管
        deptManagerUpdate();
        // 删除部门
        deptDelete();
        // 批量导入部门
        departmentImport();
        // 部门用户列表
        deptMemberList();
        // 根据集成模式通讯录的部门ID获取部门编号
        deptByIntegrateId();
    }

    private static void departmentImport() throws Exception {
        if (IMPORT_DEPARTMENTS.isEmpty()) {
            System.out.println("departmentImport skipped: 全量导入部门会覆盖企业部门树，请先配置 IMPORT_DEPARTMENTS");
            return;
        }
        Map<String, Object> result = deptApiClient.departmentImport(IMPORT_DEPARTMENTS, null);
        System.out.println("departmentImport result \n" + result);
    }

    private static void deptByIntegrateId() throws Exception {
        if (INTEGRATE_ID.trim().isEmpty()) {
            System.out.println("deptByIntegrateId skipped: 仅集成通讯录模式支持，请先配置 INTEGRATE_ID");
            return;
        }
        Map<String, Object> result = deptApiClient.deptByIntegrateId(INTEGRATE_ID.trim(), null);
        System.out.println("deptByIntegrateId result \n" + result);
    }

    private static void deptDelete() throws Exception {
        Map<String, Object> result = deptApiClient.deptDelete(DEPT_NO, null);
        System.out.println("deptDelete result \n" + result);
    }

    private static void deptUpdate() throws Exception {
        Map<String, Object> result = deptApiClient.deptUpdate(DEPT_NO, DEPT_NAME + DEPT_NO + "_update", null);
        System.out.println("deptUpdate result \n" + result);
    }

    private static void deptManagerGet() throws Exception {
        Map<String, Object> result = deptApiClient.deptManagerGet(DEPT_NO, null);
        System.out.println("deptManagerGet result \n" + result);
    }

    private static void deptManagerUpdate() throws Exception {
        Map<String, Object> result = deptApiClient.deptManagerUpdate(DEPT_NO, Collections.emptyList(), null);
        System.out.println("deptManagerUpdate result \n" + result);
    }

    private static void deptList() throws Exception {
        Map<String, Object> result = deptApiClient.deptList(PARENT_NO, false, null);
        System.out.println("deptList result \n" + result);
    }

    private static void deptCreate() throws Exception {
        DeptCreateParam param = new DeptCreateParam(DEPT_NAME + DEPT_NO);
        param.setDept_no(DEPT_NO);
        param.setParent_no(PARENT_NO);
        Map<String, Object> result = deptApiClient.deptCreate(param, null);
        System.out.println("deptCreate result \n" + result);
    }

    private static void deptMemberList() throws Exception {
        Map<String, Object> result = deptApiClient.deptMemberList(DEPT_NO, true, null);
        System.out.println("deptMemberList result \n" + result);
    }
}
