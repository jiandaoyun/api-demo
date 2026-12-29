from datetime import datetime, timedelta, timezone

from jiandaoyun_api_demo.api.platform.audit_log import AuditLogApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

auditLogApiClient = AuditLogApiClient(HttpConstant.API_KEY, HttpConstant.HOST)


# 测试 获取审计日志类型定义
def auditLogDomains():
    result = auditLogApiClient.auditLogDomains()
    print('auditLogDomains result:', result)
    return result


# 测试 获取审计日志明细
def auditLogList(domain='login'):
    now = datetime.now(timezone.utc)
    start = now - timedelta(days=7)
    time_range = {
        'start': start.strftime('%Y-%m-%dT%H:%M:%S.000Z'),
        'end': now.strftime('%Y-%m-%dT%H:%M:%S.000Z'),
    }
    result = auditLogApiClient.auditLogList(domain, time_range, {'limit': 20})
    print('auditLogList result:', result)


if __name__ == '__main__':
    domains_res = auditLogDomains()
    domains = domains_res.get('domains', []) if isinstance(domains_res, dict) else []
    first_domain = domains[0]['domain'] if domains else 'login'
    auditLogList(first_domain)
