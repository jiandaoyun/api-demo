import unittest
from unittest.mock import patch

from jiandaoyun_api_demo.api.arch.external_member import ExternalMemberApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

externalMemberApiClient = ExternalMemberApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

external_username = "external_user_001"


class TestExternalMemberApi(unittest.TestCase):
    # 测试 获取外部用户信息（v6）
    @patch.object(externalMemberApiClient, 'send_post')
    def test_user_info(self, mock_send_post):
        externalMemberApiClient.userInfo(external_username)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/external/user/get")
        self.assertEqual(request_param.data, {'username': external_username})

    # 测试 修改外部用户（v6）
    @patch.object(externalMemberApiClient, 'send_post')
    def test_user_update(self, mock_send_post):
        options = {'name': '外部小简', 'roles': [101]}
        externalMemberApiClient.userUpdate(external_username, options)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/external/user/update")
        self.assertEqual(
            request_param.data,
            {'name': '外部小简', 'roles': [101], 'username': external_username},
        )
        self.assertEqual(options, {'name': '外部小简', 'roles': [101]})

    # 测试 删除外部用户（v6）
    @patch.object(externalMemberApiClient, 'send_post')
    def test_user_delete(self, mock_send_post):
        externalMemberApiClient.userDelete(external_username)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/external/user/delete")
        self.assertEqual(request_param.data, {'username': external_username})

    # 测试 批量删除外部用户（v6）
    @patch.object(externalMemberApiClient, 'send_post')
    def test_user_batch_delete(self, mock_send_post):
        usernames = [external_username, "external_user_002"]
        externalMemberApiClient.userBatchDelete(usernames)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v6/corp/external/user/batch_delete")
        self.assertEqual(request_param.data, {'usernames': usernames})
