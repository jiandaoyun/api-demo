from jiandaoyun_api_demo.api.platform.corp_usage import CorpUsageApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

corpUsageApiClient = CorpUsageApiClient(HttpConstant.API_KEY, HttpConstant.HOST)


# 测试 获取平台资源用量统计
def usageOverview():
    result = corpUsageApiClient.usageOverview({})
    print('usageOverview result:', result)


# 测试 获取应用资源用量统计
def usageAppMetrics():
    result = corpUsageApiClient.usageAppMetrics({'skip': 0, 'limit': 20})
    print('usageAppMetrics result:', result)


# 测试 获取成员资源用量统计
def usageMemberMetrics():
    result = corpUsageApiClient.usageMemberMetrics({'skip': 0, 'limit': 20})
    print('usageMemberMetrics result:', result)


if __name__ == '__main__':
    usageOverview()
    usageAppMetrics()
    usageMemberMetrics()
