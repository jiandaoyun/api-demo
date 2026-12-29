package api.platform;

import constants.HttpConstant;

import java.util.HashMap;
import java.util.Map;

/**
 * 资源用量相关接口调用示例
 */
public class CorpUsageApiClientStarter {

    private static final CorpUsageApiClient corpUsageApiClient =
            new CorpUsageApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    public static void main(String[] args) throws Exception {
        usageOverview();
        usageAppMetrics();
        usageMemberMetrics();
    }

    private static void usageOverview() throws Exception {
        Map<String, Object> result = corpUsageApiClient.usageOverview(null, null);
        System.out.println("usageOverview result \n" + result);
    }

    private static void usageAppMetrics() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("skip", 0);
        options.put("limit", 20);
        Map<String, Object> result = corpUsageApiClient.usageAppMetrics(options, null);
        System.out.println("usageAppMetrics result \n" + result);
    }

    private static void usageMemberMetrics() throws Exception {
        Map<String, Object> options = new HashMap<>();
        options.put("skip", 0);
        options.put("limit", 20);
        Map<String, Object> result = corpUsageApiClient.usageMemberMetrics(options, null);
        System.out.println("usageMemberMetrics result \n" + result);
    }
}
