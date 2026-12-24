import unittest
from unittest.mock import patch

from jiandaoyun_api_demo.api.platform.audit_log import AuditLogApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

auditLogApiClient = AuditLogApiClient(HttpConstant.API_KEY, HttpConstant.HOST)


class TestAuditLogApi(unittest.TestCase):

    # 测试 获取审计日志类型定义
    @patch.object(auditLogApiClient, 'send_post')
    def test_audit_log_domains(self, mock_send_post):
        auditLogApiClient.auditLogDomains()
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/audit_log/domains")
        self.assertEqual(request_param.data, {})

    # 测试 获取审计日志明细
    @patch.object(auditLogApiClient, 'send_post')
    def test_audit_log_list(self, mock_send_post):
        time_range = {
            'start': '2026-12-17T00:00:00.000Z',
            'end': '2026-12-24T00:00:00.000Z',
        }
        options = {'limit': 20}
        auditLogApiClient.auditLogList('login', time_range, options)
        request_param = mock_send_post.call_args[0][0]
        self.assertEqual(request_param.path, "/v1/audit_log/list")
        self.assertEqual(
            request_param.data,
            {'limit': 20, 'domain': 'login', 'time_range': time_range},
        )
        self.assertEqual(options, {'limit': 20})
