# fxpub-api-demo/python

简道云 openApi 调用示例 python 版本。

## 环境要求

* 最低支持版本：`Python 3.8+`
* 当前开发验证环境：`Python 3.12`

## 安装

```shell
pip install jiandaoyun-api-demo
```

## 目录结构

* `src/jiandaoyun_api_demo/__init__.py`：统一导出入口
* `src/jiandaoyun_api_demo/api/jdy`：应用、表单、表单数据、文件、流程相关 API
* `src/jiandaoyun_api_demo/api/arch`：部门、成员、外部用户、角色、角色组、企业互联相关 API
* `src/jiandaoyun_api_demo/api/platform`：资源用量、审计日志等平台管理 API
* `src/jiandaoyun_api_demo/constants`：接口路径与测试环境常量
* `src/jiandaoyun_api_demo/model`：公共请求基类（`ApiClient`）、结构化错误（`APIError`）与请求参数实体
* `src/jiandaoyun_api_demo/util`：全局限流器（`Limiter`）与 JSON 编码工具
* `starter/`：真实接口联调示例脚本
* `test/`：单元测试

## 快速开始

### 鉴权配置与最小调用示例

在简道云开放平台获取 `API_KEY` 后，导入对应模块的客户端即可发起调用。接口方法的 `version` 参数省略时默认使用该接口支持的最新版本，也可按需显式指定支持的旧版本。

```python
from jiandaoyun_api_demo import AppApiClient, APIError

client = AppApiClient('YOUR_API_KEY', 'https://api.jiandaoyun.com/api')

try:
    app_list = client.appList(skip=0, limit=10)
    print(app_list)
except APIError as err:
    print(f'API error: status={err.status_code} code={err.code} msg={err.message}')
```

## 限流与错误处理

### 限流说明

* 公共请求层保留全局默认限流器 `limiter`，默认限制为 **50 次/秒**，普通接口默认超时时间为 **5 秒**。
* 本示例 **未实现接口级限流，也不会自动重试**。各接口的实际频率限制以简道云开放平台文档为准，针对低频接口、分页拉取或高并发场景，请调用方自行控制请求速率。

### 结构化错误（`APIError`）

当服务端返回 HTTP 状态码 `>= 400` 时，客户端会抛出 `APIError` 异常，包含以下属性：

| 属性 | 类型 | 说明 |
|---|---|---|
| `status_code` | `int` | HTTP 状态码 |
| `code` | `int` | 服务端业务错误码；未返回或无法解析时为 `0` |
| `message` | `str` | 服务端错误描述；缺失时回退为 HTTP 状态说明 |

可通过捕获 `APIError` 获取具体错误码并自行处理（例如遇到 `8304` 频率超限时退避重试）：

```python
from jiandaoyun_api_demo import AppApiClient, APIError

client = AppApiClient('YOUR_API_KEY', 'https://api.jiandaoyun.com/api')

try:
    client.appList(skip=0, limit=10)
except APIError as err:
    if err.code == 8304:
        # 接口请求频率超限，按业务需要退避后重试
        pass
```

## 本地开发与测试

1. 安装依赖（推荐使用虚拟环境或 conda）：

```shell
cd python
pip install -e .
```

2. 运行单元测试（不依赖线上环境）：

```shell
# 运行全部单测
python -m unittest discover -s test -p "*_test.py" -v

# 运行单个测试文件
python -m unittest test/api/jdy/form_data_test.py -v
```

3. 运行真实接口联调示例：
   - 修改 `src/jiandaoyun_api_demo/constants/http_constant.py` 中的 `API_KEY`、`HOST`、`APP_ID`、`ENTRY_ID`（部分脚本还需按实际环境填写对应配置，如流程表单 ID、外部用户编号、集成部门 ID）。
   - 执行对应 starter 脚本：

```shell
python -m starter.api.jdy.app_starter
```
