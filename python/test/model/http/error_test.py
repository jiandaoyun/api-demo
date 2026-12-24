import unittest

from jiandaoyun_api_demo.model.http.error import APIError, create_api_error


class TestAPIError(unittest.TestCase):

    def test_standard_json_error(self):
        err = create_api_error(400, '{"code":8304,"msg":"接口请求频率超限"}', 'Bad Request')
        self.assertIsInstance(err, Exception)
        self.assertIsInstance(err, APIError)
        self.assertEqual(err.status_code, 400)
        self.assertEqual(err.code, 8304)
        self.assertEqual(err.message, '接口请求频率超限')
        self.assertEqual(str(err), '接口请求频率超限')

    def test_non_json_body_falls_back_to_code_0_and_status_text(self):
        err = create_api_error(502, '<html>502 Bad Gateway</html>')
        self.assertEqual(err.status_code, 502)
        self.assertEqual(err.code, 0)
        self.assertEqual(err.message, 'Bad Gateway')
