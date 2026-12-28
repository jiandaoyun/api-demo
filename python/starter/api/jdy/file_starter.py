import os

from jiandaoyun_api_demo.constants.http_constant import HttpConstant
from jiandaoyun_api_demo.api.jdy.file import FileApiClient
from jiandaoyun_api_demo.model.http.http_request_param import generateTransactionId

fileApiDemo = FileApiClient(HttpConstant.API_KEY, HttpConstant.HOST)


# 测试 获取文件上传凭证和上传地址接口
def uploadToken(transaction_id):
    result = fileApiDemo.uploadToken(HttpConstant.APP_ID, HttpConstant.ENTRY_ID, transaction_id=transaction_id)
    print('uploadToken result:', result)
    return result


def uploadFile(url, token):
    file_path = os.path.join(os.path.dirname(__file__), 'file_upload.txt')
    with open(file_path, 'rb') as fp:
        file = {'file': ('file_upload.txt', fp, 'application/txt')}
        result = fileApiDemo.uploadFile(url, token, file)
    print('uploadFile result:', result)


if __name__ == '__main__':
    # 生成 transaction_id，上传附件后可在创建/更新表单数据时传入同一 transaction_id 关联附件
    transaction_id = generateTransactionId()
    token_result = uploadToken(transaction_id)
    url = token_result['token_and_url_list'][0]['url']
    token = token_result['token_and_url_list'][0]['token']
    uploadFile(url, token)
