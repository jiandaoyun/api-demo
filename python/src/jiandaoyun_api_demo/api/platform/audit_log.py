from ...constants.http_constant import HttpConstant
from ...model.http.api_client import ApiClient
from ...model.http.http_request_param import HttpRequestParam

# 合法的版本
valid_versions = ('v1',)
# 默认版本
default_version = 'v1'


class AuditLogApiClient(ApiClient):

    def __init__(self, api_key, host):
        ApiClient.__init__(self, api_key, host, valid_versions, default_version)

    """
    获取审计日志类型定义（v1）
    Arguments:
        version: 版本
    """

    def auditLogDomains(self, version=default_version):
        path = HttpConstant.AUDIT_LOG_PATH.format(
            version=self.getValidVersion(version),
            suffix='domains',
        )
        request_param = HttpRequestParam(path, {})
        return self.send_post(request_param)

    """
    获取审计日志明细（v1）
    Arguments:
        domain: str 日志领域类型
        time_range: dict 时间范围，如 {'start': '...', 'end': '...'}
        options: dict 可选参数，如 limit、cursor
        version: 版本
    """

    def auditLogList(self, domain, time_range, options=None, version=default_version):
        path = HttpConstant.AUDIT_LOG_PATH.format(
            version=self.getValidVersion(version),
            suffix='list',
        )
        payload = dict(options) if options else {}
        payload['domain'] = domain
        payload['time_range'] = time_range
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)
