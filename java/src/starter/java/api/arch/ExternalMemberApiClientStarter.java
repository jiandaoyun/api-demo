package api.arch;

import constants.HttpConstant;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 外部用户相关接口调用示例
 */
public class ExternalMemberApiClientStarter {

    // 外部成员删除后不会恢复，请替换为临时测试的外部用户编号
    private static final String EXTERNAL_USERNAME = "";

    private static final ExternalMemberApiClient externalMemberApiClient =
            new ExternalMemberApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    public static void main(String[] args) throws Exception {
        if (EXTERNAL_USERNAME.isEmpty()) {
            System.out.println("skip ExternalMemberApiClientStarter: 请先配置真实的 EXTERNAL_USERNAME");
            return;
        }
        userInfo();
        userUpdate();
        userDelete();
        userBatchDelete();
    }

    private static void userInfo() throws Exception {
        Map<String, Object> result = externalMemberApiClient.userInfo(EXTERNAL_USERNAME, null);
        System.out.println("external userInfo result \n" + result);
    }

    private static void userUpdate() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("name", "外部小简");
        Map<String, Object> result = externalMemberApiClient.userUpdate(EXTERNAL_USERNAME, options, null);
        System.out.println("external userUpdate result \n" + result);
    }

    private static void userDelete() throws Exception {
        Map<String, Object> result = externalMemberApiClient.userDelete(EXTERNAL_USERNAME, null);
        System.out.println("external userDelete result \n" + result);
    }

    private static void userBatchDelete() throws Exception {
        Map<String, Object> result =
                externalMemberApiClient.userBatchDelete(Collections.singletonList(EXTERNAL_USERNAME), null);
        System.out.println("external userBatchDelete result \n" + result);
    }
}
