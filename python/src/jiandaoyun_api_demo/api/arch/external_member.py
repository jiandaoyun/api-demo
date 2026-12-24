from ...model.http.api_client import ApiClient
from ...constants.http_constant import HttpConstant
from ...model.http.http_request_param import HttpRequestParam

# 合法的版本
valid_versions = ('v6',)
# 默认版本
default_version = 'v6'


class ExternalMemberApiClient(ApiClient):

    def __init__(self, api_key, host):
        ApiClient.__init__(self, api_key, host, valid_versions, default_version)

    """
    获取外部用户信息（v6）
    Arguments:
        username: str 外部用户编号
        version: 版本
    """

    def userInfo(self, username, version=default_version):
        path = HttpConstant.EXTERNAL_MEMBER_PATH.format(
            version=self.getValidVersion(version),
            suffix='get',
        )
        request_param = HttpRequestParam(path, {'username': username})
        return self.send_post(request_param)

    """
    修改外部用户（v6）
    Arguments:
        username: str 外部用户编号
        options: dict 可选参数，如 name、roles
        version: 版本
    """

    def userUpdate(self, username, options=None, version=default_version):
        path = HttpConstant.EXTERNAL_MEMBER_PATH.format(
            version=self.getValidVersion(version),
            suffix='update',
        )
        payload = dict(options) if options else {}
        payload['username'] = username
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    删除外部用户（v6）
    Arguments:
        username: str 外部用户编号
        version: 版本
    """

    def userDelete(self, username, version=default_version):
        path = HttpConstant.EXTERNAL_MEMBER_PATH.format(
            version=self.getValidVersion(version),
            suffix='delete',
        )
        request_param = HttpRequestParam(path, {'username': username})
        return self.send_post(request_param)

    """
    批量删除外部用户（v6）
    Arguments:
        usernames: list[str] 外部用户编号列表
        version: 版本
    """

    def userBatchDelete(self, usernames, version=default_version):
        path = HttpConstant.EXTERNAL_MEMBER_PATH.format(
            version=self.getValidVersion(version),
            suffix='batch_delete',
        )
        request_param = HttpRequestParam(path, {'usernames': usernames})
        return self.send_post(request_param)
