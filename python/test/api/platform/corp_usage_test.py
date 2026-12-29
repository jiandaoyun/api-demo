import unittest
from unittest.mock import patch

from jiandaoyun_api_demo.api.platform.corp_usage import CorpUsageApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

corpUsageApiClient = CorpUsageApiClient(HttpConstant.API_KEY, HttpConstant.HOST)


class TestCorpUsageApi(unittest.TestCase):

    # 测试 获取平台资源用量统计
    @patch.object(corpUsageApiClient, 'send_post')
    def test_usage_overview(self, mock_send_post):
        corpUsageApiClient.usageOverview({})
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/corp_usage/overview")
        self.assertEqual(request_param.data, {})

    # 测试 获取应用资源用量统计
    @patch.object(corpUsageApiClient, 'send_post')
    def test_usage_app_metrics(self, mock_send_post):
        options = {'skip': 0, 'limit': 20}
        corpUsageApiClient.usageAppMetrics(options)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/corp_usage/app_metrics")
        self.assertEqual(request_param.data, {'skip': 0, 'limit': 20})
        self.assertIsNot(request_param.data, options)

    # 测试 获取成员资源用量统计
    @patch.object(corpUsageApiClient, 'send_post')
    def test_usage_member_metrics(self, mock_send_post):
        options = {'skip': 0, 'limit': 20}
        corpUsageApiClient.usageMemberMetrics(options)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/corp_usage/member_metrics")
        self.assertEqual(request_param.data, {'skip': 0, 'limit': 20})
        self.assertIsNot(request_param.data, options)
