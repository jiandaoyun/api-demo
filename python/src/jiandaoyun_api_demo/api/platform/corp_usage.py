from ...constants.http_constant import HttpConstant
from ...model.http.api_client import ApiClient
from ...model.http.http_request_param import HttpRequestParam

# 合法的版本
valid_versions = ('v1',)
# 默认版本
default_version = 'v1'


class CorpUsageApiClient(ApiClient):

    def __init__(self, api_key, host):
        ApiClient.__init__(self, api_key, host, valid_versions, default_version)

    """
    获取平台资源用量统计（v1）
    Arguments:
        options: dict 可选参数
        version: 版本
    """

    def usageOverview(self, options=None, version=default_version):
        path = HttpConstant.CORP_USAGE_PATH.format(
            version=self.getValidVersion(version),
            suffix='overview',
        )
        payload = dict(options) if options else {}
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    获取应用资源用量统计（v1）
    Arguments:
        options: dict 可选参数，如 skip、limit
        version: 版本
    """

    def usageAppMetrics(self, options=None, version=default_version):
        path = HttpConstant.CORP_USAGE_PATH.format(
            version=self.getValidVersion(version),
            suffix='app_metrics',
        )
        payload = dict(options) if options else {}
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    获取成员资源用量统计（v1）
    Arguments:
        options: dict 可选参数，如 skip、limit
        version: 版本
    """

    def usageMemberMetrics(self, options=None, version=default_version):
        path = HttpConstant.CORP_USAGE_PATH.format(
            version=self.getValidVersion(version),
            suffix='member_metrics',
        )
        payload = dict(options) if options else {}
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)
