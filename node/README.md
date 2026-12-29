# fxpub-api-demo/node

简道云 openApi 调用示例 node 版本

## 环境要求

* 最低支持版本：`Node.js 14.18.2+`
* 当前开发验证环境：`Node.js 24 LTS`

## 安装

```shell
npm install @jiandaoyun/api-demo
```

## 目录结构

* `src/api/jdy`：应用、表单、表单数据、文件、流程相关 API
* `src/api/arch`：部门、成员、外部用户、角色、角色组、企业互联相关 API
* `src/api/platform`：资源用量、审计日志等平台管理 API
* `src/base`：公共请求基类（`ApiClient`）、全局限流器（`Limiter`）与结构化错误（`APIError`）
* `src/constants`：接口路径与测试环境常量
* `src/index.js`：统一导出入口

## 快速开始

### 鉴权配置与最小调用示例

在简道云开放平台获取 `API_KEY` 后，初始化对应模块的客户端即可发起调用。第 3 个参数 `version` 省略时默认使用该客户端支持的最新版本，也可按需显式指定支持的旧版本。

```js
const { AppApiClient, APIError } = require('@jiandaoyun/api-demo');
// ESM 项目也可使用：
// import { AppApiClient, APIError } from '@jiandaoyun/api-demo';

async function main() {
    const client = new AppApiClient('YOUR_API_KEY', 'https://api.jiandaoyun.com/api');
    try {
        const appList = await client.appList({ skip: 0, limit: 10 });
        console.log(JSON.stringify(appList, null, 2));
    } catch (err) {
        if (err instanceof APIError) {
            console.error(`API error: status=${err.statusCode} code=${err.code} msg=${err.message}`);
        } else {
            console.error(err);
        }
    }
}

main();
```

## 限流与错误处理

### 限流说明

* 公共请求层保留全局默认限流器 `defaultLimiter`，默认限制为 **50 次/秒**。
* 本示例 **未实现接口级限流，也不会自动重试**。各接口的实际频率限制以简道云开放平台文档为准，针对低频接口、分页拉取或高并发场景，请调用方自行控制请求速率。

### 结构化错误（`APIError`）

当服务端返回非 `2xx` HTTP 状态码时，客户端会抛出 `APIError` 实例，包含以下属性：

| 属性 | 类型 | 说明 |
|---|---|---|
| `statusCode` | `number` | HTTP 状态码 |
| `code` | `number` | 服务端业务错误码；未返回或无法解析时为 `0` |
| `message` | `string` | 服务端错误描述；缺失时回退为 HTTP 状态说明 |

可通过 `instanceof APIError` 获取具体错误码并自行处理（例如遇到 `8304` 频率超限时退避重试）：

```js
try {
    await client.appList({ skip: 0, limit: 10 });
} catch (err) {
    if (err instanceof APIError && err.code === 8304) {
        // 接口请求频率超限，按业务需要退避后重试
    }
}
```

## 本地开发与测试

1. 安装依赖并构建产物：

```shell
npm install
npm run build
```

2. 运行基础组件单元测试（不依赖线上环境）：

```shell
npm run test:unit
```

3. 运行接口集成测试：
   - 修改 `src/constants/http_constant.js` 中的 `API_KEY`、`HOST`、`APP_ID`、`ENTRY_ID`（部分用例还需按实际环境填写对应测试文件中的配置，如流程表单 ID、外部用户编号）。
   - 执行单个测试文件或全部测试：

```shell
# 运行指定接口测试
npx jest test/api/jdy/app.test.js

# 运行全部测试
npm test
```
