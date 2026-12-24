from ...model.http.api_client import ApiClient
from ...constants.http_constant import HttpConstant
from ...model.http.http_request_param import HttpRequestParam

# 合法的版本
valid_versions = ('v5', 'v6')
# 默认版本
default_version = 'v6'


class DeptApiClient(ApiClient):

    def __init__(self, api_key, host):
        ApiClient.__init__(self, api_key, host, valid_versions, default_version)

    """
    创建 部门（v5 / v6，默认 v6）
    Arguments:
        dept_create_param: DeptCreateParam class 对象或 dict
        version: 版本
    """

    def deptCreate(self, dept_create_param, version=default_version):
        path = HttpConstant.DEPT_PATH.format(suffix='create',
                                             version=self.getValidVersion(version))
        request_param = HttpRequestParam(path, dept_create_param)
        return self.send_post(request_param)

    """
    获取部门编号对应部门列表 （递归）（v5 / v6，默认 v6）
    Arguments:
        dept_no: int 部门编号
        has_child: bool 是否递归获取子部门
        version: 版本
    """

    def deptList(self, dept_no, has_child, version=default_version):
        url = HttpConstant.DEPT_PATH.format(version=self.getValidVersion(version), suffix='list')
        request_param = HttpRequestParam(url, {"has_child": has_child, 'dept_no': dept_no})
        return self.send_post(request_param)

    """
    根据部门编号 更新部门（v5 / v6，默认 v6）
    Arguments:
        dept_no: int 部门编号
        name: str 新的部门名称，或 dict 可选参数（如 {'name': '...', 'parent_no': 1}）
        version: 版本
    """

    def deptUpdate(self, dept_no, name, version=default_version):
        url = HttpConstant.DEPT_PATH.format(version=self.getValidVersion(version), suffix='update')
        if isinstance(name, dict):
            payload = dict(name)
            payload['dept_no'] = dept_no
        else:
            payload = {"name": name, 'dept_no': dept_no}
        request_param = HttpRequestParam(url, payload)
        return self.send_post(request_param)

    """
    根据部门编号 删除部门（v5）
    Arguments:
        dept_no: int 部门编号
        version: 版本（仅支持 v5）
    """

    def deptDelete(self, dept_no, version='v5'):
        url = HttpConstant.DEPT_PATH.format(
            version='v5',
            suffix='delete',
        )
        request_param = HttpRequestParam(url, {'dept_no': dept_no})
        return self.send_post(request_param)

    """
    根据集成模式通讯录的部门ID获取部门编号（v5 / v6，默认 v6）
    Arguments:
        integrate_id: string
        version: 版本
    """

    def deptByIntegrateId(self, integrate_id, version=default_version):
        url = HttpConstant.DEPT_PATH.format(suffix='dept_no/get',
                                            version=self.getValidVersion(version))
        request_param = HttpRequestParam(url, {"integrate_id": integrate_id})
        return self.send_post(request_param)

    """
    批量导入部门（v5）
    Arguments:
        departments: list<DeptCreateParam | dict>
        version: 版本（仅支持 v5）
    """

    def departmentImport(self, departments, version='v5'):
        url = HttpConstant.DEPT_PATH.format(
            suffix='import',
            version='v5',
        )
        request_param = HttpRequestParam(url, {"departments": departments})
        return self.send_post(request_param)

    """
    获取部门主管列表（v6）
    Arguments:
        dept_no: int 部门编号
        version: 版本（仅支持 v6）
    """

    def deptManagerGet(self, dept_no, version='v6'):
        url = HttpConstant.DEPT_PATH.format(
            suffix='manager/get',
            version='v6',
        )
        request_param = HttpRequestParam(url, {'dept_no': dept_no})
        return self.send_post(request_param)

    """
    设置部门主管（v6）
    Arguments:
        dept_no: int 部门编号
        managers: list[str] 部门主管成员编号列表
        version: 版本（仅支持 v6）
    """

    def deptManagerUpdate(self, dept_no, managers, version='v6'):
        url = HttpConstant.DEPT_PATH.format(
            suffix='manager/update',
            version='v6',
        )
        request_param = HttpRequestParam(url, {'dept_no': dept_no, 'managers': managers})
        return self.send_post(request_param)
