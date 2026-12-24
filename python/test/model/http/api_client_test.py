import unittest
from unittest.mock import MagicMock, patch

import jiandaoyun_api_demo
from jiandaoyun_api_demo.model.http import api_client as api_client_module
from jiandaoyun_api_demo.model.http.api_client import ApiClient, DEFAULT_TIMEOUT, limiter, lock
from jiandaoyun_api_demo.model.http.error import APIError
from jiandaoyun_api_demo.model.http.http_request_param import HttpRequestParam


class TestApiClient(unittest.TestCase):

    def setUp(self):
        self.client = ApiClient('test_key', 'https://api.jiandaoyun.com/api', ('v5',), 'v5')

    def test_default_limiter_is_50_per_second(self):
        self.assertEqual(limiter.bucket, 1000)
        self.assertEqual(len(limiter.request_time_list), 50)

    @patch.object(api_client_module.limiter, 'tryBeforeRun')
    @patch('jiandaoyun_api_demo.model.http.api_client.requests.post')
    def test_send_post_releases_lock_before_request_and_sets_timeout(self, mock_post, mock_try):
        mock_res = MagicMock()
        mock_res.status_code = 200
        mock_res.text = '{"status":"success"}'
        mock_res.json.return_value = {'status': 'success'}

        def assert_lock_released(*args, **kwargs):
            self.assertFalse(lock.locked())
            return mock_res

        mock_post.side_effect = assert_lock_released

        result = self.client.send_post(HttpRequestParam('/v5/test', {}))
        self.assertEqual(result, {'status': 'success'})
        mock_try.assert_called_once()
        mock_post.assert_called_once_with(
            url='https://api.jiandaoyun.com/api/v5/test',
            data='{}',
            headers={
                'Authorization': 'Bearer test_key',
                'Content-Type': 'application/json;charset=utf-8',
            },
            timeout=DEFAULT_TIMEOUT,
        )

    @patch.object(api_client_module.limiter, 'tryBeforeRun')
    @patch('jiandaoyun_api_demo.model.http.api_client.requests.post')
    def test_send_post_raises_api_error_on_http_error(self, mock_post, mock_try):
        mock_res = MagicMock()
        mock_res.status_code = 400
        mock_res.reason = 'Bad Request'
        mock_res.text = '{"code":8304,"msg":"接口请求频率超限"}'
        mock_post.return_value = mock_res

        with self.assertRaises(APIError) as ctx:
            self.client.send_post(HttpRequestParam('/v5/test', {'a': 1}))

        err = ctx.exception
        self.assertEqual(err.status_code, 400)
        self.assertEqual(err.code, 8304)
        self.assertEqual(err.message, '接口请求频率超限')

    @patch('jiandaoyun_api_demo.model.http.api_client.requests.post')
    def test_send_post_with_file(self, mock_post):
        mock_res = MagicMock()
        mock_res.status_code = 200
        mock_res.text = ''
        mock_post.return_value = mock_res

        result = self.client.send_post_with_file('https://upload.example.com', {'token': 't'}, {'file': b'abc'})
        self.assertEqual(result, 'success')
        mock_post.assert_called_once_with(
            url='https://upload.example.com',
            files={'file': b'abc'},
            data={'token': 't'},
        )

    def test_all_clients_valid_versions_are_tuples(self):
        client_classes = [
            getattr(jiandaoyun_api_demo, name)
            for name in jiandaoyun_api_demo.__all__
            if isinstance(getattr(jiandaoyun_api_demo, name), type)
            and issubclass(getattr(jiandaoyun_api_demo, name), ApiClient)
            and getattr(jiandaoyun_api_demo, name) is not ApiClient
        ]
        self.assertGreater(len(client_classes), 0)
        for cls in client_classes:
            client = cls('test_key', 'https://api.jiandaoyun.com/api')
            self.assertIsInstance(client.valid_versions, tuple, cls.__name__)
            self.assertEqual(client.getValidVersion(''), client.default_version, cls.__name__)
            self.assertEqual(client.getValidVersion('v'), client.default_version, cls.__name__)
            self.assertEqual(client.getValidVersion('5'), client.default_version, cls.__name__)
