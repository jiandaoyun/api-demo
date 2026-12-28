import unittest
from unittest.mock import patch
from jiandaoyun_api_demo.constants.http_constant import HttpConstant
from jiandaoyun_api_demo.api.jdy.file import FileApiClient

fileApiClient = FileApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

class TestSendEmail(unittest.TestCase):
    # 测试 获取文件上传凭证和上传地址接口（默认自动生成 transaction_id）
    @patch.object(fileApiClient, 'send_post')
    def test_upload_token(self, mock_send_post):
        fileApiClient.uploadToken(HttpConstant.APP_ID, HttpConstant.ENTRY_ID)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.data["app_id"], HttpConstant.APP_ID)
        self.assertEqual(request_param.data["entry_id"], HttpConstant.ENTRY_ID)
        self.assertTrue(request_param.data["transaction_id"])
        self.assertEqual(request_param.path, "/v5/app/entry/file/get_upload_token")

    # 测试 获取文件上传凭证和上传地址接口（指定 transaction_id 以便后续写入表单数据复用）
    @patch.object(fileApiClient, 'send_post')
    def test_upload_token_with_transaction_id(self, mock_send_post):
        transaction_id = "custom-transaction-id-001"
        fileApiClient.uploadToken(HttpConstant.APP_ID, HttpConstant.ENTRY_ID, transaction_id=transaction_id)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.data["app_id"], HttpConstant.APP_ID)
        self.assertEqual(request_param.data["entry_id"], HttpConstant.ENTRY_ID)
        self.assertEqual(request_param.data["transaction_id"], transaction_id)
        self.assertEqual(request_param.path, "/v5/app/entry/file/get_upload_token")

    # 测试 位置参数兼容（第 3 位仍为 version，避免被误当作 transaction_id）
    @patch.object(fileApiClient, 'send_post')
    def test_upload_token_positional_version_compat(self, mock_send_post):
        fileApiClient.uploadToken(HttpConstant.APP_ID, HttpConstant.ENTRY_ID, "v5")
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v5/app/entry/file/get_upload_token")
        self.assertTrue(request_param.data["transaction_id"])
        self.assertNotEqual(request_param.data["transaction_id"], "v5")
