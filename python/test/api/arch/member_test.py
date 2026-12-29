import unittest
from unittest.mock import patch
from jiandaoyun_api_demo.model.user.user_create_param import UserCreateParam
from jiandaoyun_api_demo.model.user.user_update_param import UserUpdateParam
from jiandaoyun_api_demo.api.arch.member import MemberApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant
import random

memberApiClient = MemberApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

random = str(random.randint(100, 200))
name = 'name' + random
user_name = 'user_name' + random

deptNo = 1


class TestMemberApi(unittest.TestCase):
    # 测试 创建成员（默认 v6，兼容 v5）
    @patch.object(memberApiClient, 'send_post')
    def test_user_create(self, mock_send_post):
        user_create_param = UserCreateParam(name, user_name)
        user_create_param.setDepartments([deptNo])
        memberApiClient.userCreate(user_create_param)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/create")
        self.assertEqual(request_param.data.name, name)
        self.assertEqual(request_param.data.username, user_name)

        memberApiClient.userCreate(user_create_param, version='v5')
        request_param_v5 = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_v5.path, "/v5/corp/user/create")

    # 测试 获取部门成员（递归，仅支持 v5）
    @patch.object(memberApiClient, 'send_post')
    def test_dept_member_list(self, mock_send_post):
        memberApiClient.deptMemberList(deptNo, True)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v5/corp/department/user/list")
        self.assertEqual(request_param.data["dept_no"], deptNo)
        self.assertEqual(request_param.data["has_child"], True)

        memberApiClient.deptMemberList(deptNo, True, version='v6')
        request_param_fallback = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_fallback.path, "/v5/corp/department/user/list")

    # 测试 获取成员（默认 v6，兼容 v5）
    @patch.object(memberApiClient, 'send_post')
    def test_user_info(self, mock_send_post):
        memberApiClient.userInfo(user_name)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/get")
        self.assertEqual(request_param.data["username"], user_name)

        memberApiClient.userInfo(user_name, version='v5')
        request_param_v5 = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_v5.path, "/v5/corp/user/get")

    # 测试 更新成员（默认 v6，支持 UserUpdateParam 与 dict）
    @patch.object(memberApiClient, 'send_post')
    def test_user_update(self, mock_send_post):
        user_update_param = UserUpdateParam(name, user_name)
        user_update_param.setDepartments([101, 201])
        user_update_param.setName(name + '_update')
        user_update_param.setExt({'_widget_1': 'val'})
        memberApiClient.userUpdate(user_update_param)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/update")
        self.assertEqual(request_param.data["departments"], [101, 201])
        self.assertEqual(request_param.data["name"], name + '_update')
        self.assertEqual(request_param.data["username"], user_name)
        self.assertEqual(request_param.data["ext"], {'_widget_1': 'val'})

        memberApiClient.userUpdate({'username': user_name, 'name': name + '_dict'})
        request_param_dict = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_dict.path, "/v6/corp/user/update")
        self.assertEqual(request_param_dict.data, {'username': user_name, 'name': name + '_dict'})

        # 集成模式仅更新 ext 时，未设置的 name / departments 不应出现在请求体中
        ext_only_param = UserUpdateParam(None, user_name)
        ext_only_param.setExt({'_widget_1': 'val'})
        memberApiClient.userUpdate(ext_only_param)
        request_param_ext = mock_send_post.call_args[0][0]
        self.assertEqual(request_param_ext.path, "/v6/corp/user/update")
        self.assertEqual(request_param_ext.data, {'username': user_name, 'ext': {'_widget_1': 'val'}})

    # 测试 删除成员（默认 v6）
    @patch.object(memberApiClient, 'send_post')
    def test_user_delete(self, mock_send_post):
        memberApiClient.userDelete(user_name)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/delete")
        self.assertEqual(request_param.data["username"], user_name)

    # 测试 批量导入成员（默认 v6）
    @patch.object(memberApiClient, 'send_post')
    def test_user_import(self, mock_send_post):
        user_import_param = UserCreateParam(user_name + '_import', user_name + '_import')
        user_import_param.setDepartments([deptNo])
        memberApiClient.userImport([user_import_param])
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/import")
        self.assertEqual(request_param.data["users"][0].username, user_name + '_import')
        self.assertEqual(request_param.data["users"][0].name, user_name + '_import')

    # 测试 批量删除成员（默认 v6）
    @patch.object(memberApiClient, 'send_post')
    def test_user_batch_delete(self, mock_send_post):
        memberApiClient.userBatchDelete([user_name + '_import'])
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/batch_delete")
        self.assertEqual(request_param.data["usernames"], [user_name + '_import'])

    # 测试 获取自定义字段列表（v6）
    @patch.object(memberApiClient, 'send_post')
    def test_user_field_list(self, mock_send_post):
        memberApiClient.userFieldList({})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/user/field/list")
        self.assertEqual(request_param.data, {})
