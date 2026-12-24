from ...model.http.api_client import ApiClient
from ...constants.http_constant import HttpConstant
from ...model.http.http_request_param import HttpRequestParam

# 合法的版本
valid_versions = ('v5', 'v6')
# 默认版本
default_version = 'v6'


class MemberApiClient(ApiClient):

    def __init__(self, api_key, host):
        ApiClient.__init__(self, api_key, host, valid_versions, default_version)

    """
     获取部门成员（递归）（v5）
     Arguments:
        dept_no: int 部门编号
        has_child: boolean 是否递归获取
        version: 版本（仅支持 v5）
    """

    def deptMemberList(self, dept_no, has_child, version='v5'):
        path = HttpConstant.DEPT_PATH.format(
            suffix='user/list',
            version='v5',
        )
        request_param = HttpRequestParam(path, {"has_child": has_child, 'dept_no': dept_no})
        return self.send_post(request_param)

    """
    创建 成员（v5 / v6，默认 v6）
    Arguments:
        user_create_param: UserCreateParam class 对象或 dict
        version: 版本
    """

    def userCreate(self, user_create_param, version=default_version):
        path = HttpConstant.MEMBER_PATH.format(suffix='create', version=self.getValidVersion(version))
        request_param = HttpRequestParam(path, user_create_param)
        return self.send_post(request_param)

    """
    根据成员名称 获取成员（v5 / v6，默认 v6）
    Arguments:
        user_name: string 用户名称
        version: 版本
    """

    def userInfo(self, user_name, version=default_version):
        path = HttpConstant.MEMBER_PATH.format(version=self.getValidVersion(version),
                                               suffix='get')
        request_param = HttpRequestParam(path, {'username': user_name})
        return self.send_post(request_param)

    """
    更新成员（v5 / v6，默认 v6）
    Arguments:
        user_update_param: UserUpdateParam class 对象或 dict
        version: 版本
    """

    def userUpdate(self, user_update_param, version=default_version):
        path = HttpConstant.MEMBER_PATH.format(version=self.getValidVersion(version), suffix='update')
        if isinstance(user_update_param, dict):
            payload = dict(user_update_param)
        else:
            payload = {'username': user_update_param.getUserName()}
            if user_update_param.getName() is not None:
                payload['name'] = user_update_param.getName()
            if user_update_param.getDepartments() is not None:
                payload['departments'] = user_update_param.getDepartments()
            if hasattr(user_update_param, 'getExt') and user_update_param.getExt() is not None:
                payload['ext'] = user_update_param.getExt()
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)

    """
    删除 成员（v5 / v6，默认 v6）
    Arguments:
        user_name: string 用户名称
        version: 版本
    """

    def userDelete(self, user_name, version=default_version):
        path = HttpConstant.MEMBER_PATH.format(version=self.getValidVersion(version),
                                               suffix='delete')
        request_param = HttpRequestParam(path, {'username': user_name})
        return self.send_post(request_param)

    """
    批量 删除 成员（v5 / v6，默认 v6）
    Arguments:
        user_name_list: list string 用户名称
        version: 版本
    """

    def userBatchDelete(self, user_name_list, version=default_version):
        path = HttpConstant.MEMBER_PATH.format(suffix='batch_delete', version=self.getValidVersion(version))
        request_param = HttpRequestParam(path, {'usernames': user_name_list})
        return self.send_post(request_param)

    '''
    批量导入成员（v5 / v6，默认 v6）
    Arguments:
        users: list<UserCreateParam | dict>
        version: 版本
    '''

    def userImport(self, users, version=default_version):
        path = HttpConstant.MEMBER_PATH.format(suffix='import', version=self.getValidVersion(version))
        request_param = HttpRequestParam(path, {'users': users})
        return self.send_post(request_param)

    """
    获取自定义字段列表（v6）
    Arguments:
        options: dict 可选参数
        version: 版本（仅支持 v6）
    """

    def userFieldList(self, options=None, version='v6'):
        path = HttpConstant.MEMBER_PATH.format(
            suffix='field/list',
            version='v6',
        )
        payload = dict(options) if options else {}
        request_param = HttpRequestParam(path, payload)
        return self.send_post(request_param)
