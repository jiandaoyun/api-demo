import unittest
from unittest.mock import patch

from jiandaoyun_api_demo.util.limit_util import Limiter


class TestLimiter(unittest.TestCase):

    @patch('jiandaoyun_api_demo.util.limit_util.time.sleep')
    @patch('jiandaoyun_api_demo.util.limit_util.time.time')
    def test_allows_within_limit_without_sleep(self, mock_time, mock_sleep):
        mock_time.return_value = 10.0
        limiter = Limiter(1000, 3)

        for _ in range(3):
            limiter.tryBeforeRun()

        mock_sleep.assert_not_called()
        self.assertEqual(limiter.seq, 0)

    @patch('jiandaoyun_api_demo.util.limit_util.time.sleep')
    @patch('jiandaoyun_api_demo.util.limit_util.time.time')
    def test_sleeps_when_exceeding_limit(self, mock_time, mock_sleep):
        mock_time.side_effect = [10.0, 10.0, 10.2]
        limiter = Limiter(1000, 2)

        limiter.tryBeforeRun()
        limiter.tryBeforeRun()
        limiter.tryBeforeRun()

        mock_sleep.assert_called_once_with(0.8)
        self.assertEqual(limiter.request_time_list[0], 11000)

    @patch('jiandaoyun_api_demo.util.limit_util.time.sleep')
    @patch('jiandaoyun_api_demo.util.limit_util.time.time')
    def test_negative_interval_returns_after_retry(self, mock_time, mock_sleep):
        # 槽位时间领先于当前时间时，睡眠并重试后直接返回，不重复推进 seq
        limiter = Limiter(1000, 2)
        limiter.request_time_list = [11000, 0]
        mock_time.side_effect = [10.5, 12.0]

        limiter.tryBeforeRun()

        mock_sleep.assert_called_once_with(1.5)
        self.assertEqual(limiter.seq, 1)
        self.assertEqual(limiter.request_time_list[0], 12000)
