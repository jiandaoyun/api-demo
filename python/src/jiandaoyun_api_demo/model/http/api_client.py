import json
import threading
import requests

from ...util.encoder_util import MyEncoder
from ...util.limit_util import Limiter
from .error import APIError, create_api_error

DEFAULT_TIMEOUT = 5

limiter = Limiter(1000, 50)

lock = threading.Lock()


class ApiClient:

    def __init__(self, api_key, host, valid_versions, default_version):
        self.api_key = api_key
        self.host = host
        self.valid_versions = valid_versions
        self.default_version = default_version

    """ 
    返回合法的版本
    """

    def getValidVersion(self, version):
        if isinstance(version, str) and version in self.valid_versions:
            return version
        return self.default_version

    """ 
    返回带有认证信息的请求头
    """

    @staticmethod
    def get_req_header(api_key):
        return {
            'Authorization': 'Bearer ' + api_key,
            'Content-Type': 'application/json;charset=utf-8'
        }

    """
    发送 post 请求
    Arguments:
        request_param: HttpRequestParam class 实例
    """

    def send_post(self, request_param):
        headers = self.get_req_header(self.api_key)
        data = None
        url = self.host + request_param.path
        # 如果有 data 的话 把 data 序列化
        if request_param.data is not None:
            if isinstance(request_param.data, dict):
                data = json.dumps(request_param.data, cls=MyEncoder)
            else:
                data = json.dumps(request_param.data.__dict__)
        # 限流（先释放锁再发网络请求，避免锁覆盖整个请求耗时）
        with lock:
            limiter.tryBeforeRun()
        # 这里传入的data,是body里面的数据。params是拼接url时的参数
        res = requests.post(url=url, data=data, headers=headers, timeout=DEFAULT_TIMEOUT)
        return self.handle_result(res)

    # 处理请求返回的结果
    def handle_result(self, res):
        if res.status_code >= 400:
            raise create_api_error(res.status_code, res.text, getattr(res, 'reason', ''))
        else:
            return "success" if len(res.text) == 0 else res.json()

    def send_post_with_file(self, url, data, file):
        response = requests.post(url=url, files=file, data=data)
        return self.handle_result(response)
