from jiandaoyun_api_demo.api.arch.external_member import ExternalMemberApiClient
from jiandaoyun_api_demo.constants.http_constant import HttpConstant

externalMemberApiClient = ExternalMemberApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

# 请替换为真实的外部用户编号
external_username = ''


# 测试 获取外部用户信息
def userInfo():
    result = externalMemberApiClient.userInfo(external_username)
    print('external userInfo result:', result)


# 测试 修改外部用户
def userUpdate():
    result = externalMemberApiClient.userUpdate(external_username, {'name': '外部小简'})
    print('external userUpdate result:', result)


# 测试 删除外部用户
def userDelete():
    result = externalMemberApiClient.userDelete(external_username)
    print('external userDelete result:', result)


# 测试 批量删除外部用户
def userBatchDelete():
    result = externalMemberApiClient.userBatchDelete([external_username])
    print('external userBatchDelete result:', result)


if __name__ == '__main__':
    userInfo()
    userUpdate()
    userDelete()
    userBatchDelete()
