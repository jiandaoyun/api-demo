import unittest
from unittest.mock import patch
from jiandaoyun_api_demo.model.dept.dept_create_param import DeptCreateParam
from jiandaoyun_api_demo.constants.http_constant import HttpConstant
from jiandaoyun_api_demo.api.arch.dept import DeptApiClient

deptApiClient = DeptApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

deptName = 'python-v6-name-'
parentNo = 1
deptNo = 14329


class TestDeptApi(unittest.TestCase):
    # 测试 创建部门（默认 v6，兼容 v5）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_create(self, mock_send_post):
        dept_create_param = DeptCreateParam(deptName + str(deptNo))
        dept_create_param.setDeptNo(deptNo)
        dept_create_param.setParentNo(parentNo)
        deptApiClient.deptCreate(dept_create_param)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/department/create")
        self.assertEqual(request_param.data.name, deptName + str(deptNo))
        self.assertEqual(request_param.data.dept_no, deptNo)
        self.assertEqual(request_param.data.parent_no, parentNo)

        deptApiClient.deptCreate(dept_create_param, version='v5')
        request_param_v5 = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_v5.path, "/v5/corp/department/create")

    # 测试 部门列表（默认 v6，兼容 v5）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_list(self, mock_send_post):
        deptApiClient.deptList(deptNo, True)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/department/list")
        self.assertEqual(request_param.data["dept_no"], deptNo)
        self.assertEqual(request_param.data["has_child"], True)

        deptApiClient.deptList(deptNo, True, version='v5')
        request_param_v5 = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_v5.path, "/v5/corp/department/list")

    # 测试 更新部门（默认 v6，支持 str 与 dict）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_update(self, mock_send_post):
        deptApiClient.deptUpdate(deptNo, 'python-update')
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/department/update")
        self.assertEqual(request_param.data["dept_no"], deptNo)
        self.assertEqual(request_param.data["name"], 'python-update')

        options = {'name': 'python-update-dict', 'parent_no': parentNo}
        deptApiClient.deptUpdate(deptNo, options)
        request_param_dict = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_dict.path, "/v6/corp/department/update")
        self.assertEqual(
            request_param_dict.data,
            {'name': 'python-update-dict', 'parent_no': parentNo, 'dept_no': deptNo},
        )
        self.assertEqual(options, {'name': 'python-update-dict', 'parent_no': parentNo})

    # 测试 删除部门（仅支持 v5）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_delete(self, mock_send_post):
        deptApiClient.deptDelete(deptNo)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v5/corp/department/delete")
        self.assertEqual(request_param.data["dept_no"], deptNo)

        deptApiClient.deptDelete(deptNo, version='v6')
        request_param_fallback = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_fallback.path, "/v5/corp/department/delete")

    # 测试 根据集成模式通讯录的部门ID获取部门编号（默认 v6）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_by_integrate_id(self, mock_send_post):
        deptApiClient.deptByIntegrateId('58335612')
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/department/dept_no/get")
        self.assertEqual(request_param.data["integrate_id"], '58335612')

    # 测试 批量导入部门（仅支持 v5）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_import(self, mock_send_post):
        departments = []
        deptOne = DeptCreateParam(deptName + '_one')
        deptOne.setParentNo(parentNo)
        deptOne.setDeptNo(parentNo + 100)
        departments.append(deptOne)
        deptTwo = DeptCreateParam(deptName + '_two')
        deptTwo.setDeptNo(parentNo + 200)
        deptTwo.setParentNo(parentNo)
        departments.append(deptTwo)
        deptApiClient.departmentImport(departments)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v5/corp/department/import")
        self.assertEqual(request_param.data["departments"][0].name, deptName + '_one')
        self.assertEqual(request_param.data["departments"][0].parent_no, parentNo)
        self.assertEqual(request_param.data["departments"][0].dept_no, parentNo + 100)
        self.assertEqual(request_param.data["departments"][1].name, deptName + '_two')
        self.assertEqual(request_param.data["departments"][1].parent_no, parentNo)
        self.assertEqual(request_param.data["departments"][1].dept_no, parentNo + 200)

        deptApiClient.departmentImport(departments, version='v6')
        request_param_fallback = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_fallback.path, "/v5/corp/department/import")

    # 测试 获取部门主管列表（v6）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_manager_get(self, mock_send_post):
        deptApiClient.deptManagerGet(deptNo)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/department/manager/get")
        self.assertEqual(request_param.data, {'dept_no': deptNo})

    # 测试 设置部门主管（v6）
    @patch.object(deptApiClient, 'send_post')
    def test_dept_manager_update(self, mock_send_post):
        managers = ['manager_1', 'manager_2']
        deptApiClient.deptManagerUpdate(deptNo, managers)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/department/manager/update")
        self.assertEqual(request_param.data, {'dept_no': deptNo, 'managers': managers})
