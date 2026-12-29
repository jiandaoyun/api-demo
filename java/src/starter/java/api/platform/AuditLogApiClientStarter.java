package api.platform;

import constants.HttpConstant;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审计日志相关接口调用示例
 */
public class AuditLogApiClientStarter {

    private static final DateTimeFormatter ISO_UTC_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    private static final AuditLogApiClient auditLogApiClient =
            new AuditLogApiClient(HttpConstant.API_KEY, HttpConstant.HOST);

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        Map<String, Object> domainsResult = auditLogDomains();
        String domain = "login";
        if (domainsResult != null && domainsResult.get("domains") instanceof List) {
            List<Map<String, Object>> domains = (List<Map<String, Object>>) domainsResult.get("domains");
            if (!domains.isEmpty() && domains.get(0).get("domain") != null) {
                domain = domains.get(0).get("domain").toString();
            }
        }
        auditLogList(domain);
    }

    private static Map<String, Object> auditLogDomains() throws Exception {
        Map<String, Object> result = auditLogApiClient.auditLogDomains(null);
        System.out.println("auditLogDomains result \n" + result);
        return result;
    }

    private static void auditLogList(String domain) throws Exception {
        Instant now = Instant.now();
        Instant start = now.minus(7, ChronoUnit.DAYS);
        Map<String, Object> timeRange = new HashMap<>();
        timeRange.put("start", ISO_UTC_FORMATTER.format(start));
        timeRange.put("end", ISO_UTC_FORMATTER.format(now));
        Map<String, Object> options = new HashMap<>();
        options.put("limit", 20);
        Map<String, Object> result = auditLogApiClient.auditLogList(domain, timeRange, options, null);
        System.out.println("auditLogList result \n" + result);
    }
}
