# fxpub-api-demo/csharp

简道云 openApi 调用示例 c# 版本

## 环境要求

* 目标框架：`.NET 10`（`net10.0`）
* 开发与验证环境：`.NET SDK 10.x`

## 目录结构

* `src/api/jdy`：应用、表单、表单数据、文件、流程相关 API（命名空间 `Src.Api.Jdy`）
* `src/api/arch`：部门、成员、外部用户、角色、角色组、企业互联相关 API（命名空间 `Src.Api.Arch`）
* `src/api/platform`：资源用量、审计日志等平台管理 API（命名空间 `Src.Api.Platform`）
* `src/base`：公共请求基类（`ApiClient`）、结构化错误（`ApiException`）、全局配置（`Global`）与限流器（`Limiter`）
* `test`：xUnit 单元测试与接口集成测试示例

## 快速开始

### 鉴权配置与最小调用示例

本目录以源码示例形式提供（未发布 NuGet 包），可直接参考或将 `src/` 下对应客户端源码拷贝到业务项目中使用。在简道云开放平台获取 `ApiKey` 后，初始化对应模块的客户端即可发起调用。构造函数第 3 个参数 `version` 留空时默认使用该客户端支持的最新版本，也可按需显式指定支持的旧版本（例如 `"v1"` / `"v2"` / `"v4"` / `"v5"`）。

```csharp
using Src.Api.Jdy;
using Src.Base;

var client = new AppApiClient(Global.Host, "YOUR_API_KEY");
try
{
    var appList = await client.appList(new Dictionary<string, object>
    {
        { "skip", 0 },
        { "limit", 10 }
    });
    Console.WriteLine(appList);
}
catch (ApiException ex)
{
    Console.Error.WriteLine($"API error: status={ex.StatusCode}, code={ex.Code}, msg={ex.Message}");
}
```

## 限流与错误处理

### 限流与超时说明

* 公共请求层保留全局默认限流器 `Global.DefaultLimiter`，默认限制为 **50 次/秒**；普通接口请求通过 `Global.DefaultHttpClient` 发送，默认超时时间为 **5 秒**；文件上传通过 `Global.UploadHttpClient` 发送，不设 5 秒短超时以避免大文件上传中断。
* 本示例 **未实现接口级限流，也不会自动重试**。各接口的实际频率限制以简道云开放平台文档为准，针对低频接口、分页拉取或高并发场景，请调用方自行控制请求速率。

### 结构化错误（`ApiException`）

当服务端返回非 2xx（HTTP 状态码 `>= 400`）时，客户端会抛出 `Src.Base.ApiException`，包含以下属性：

| 属性 | 类型 | 说明 |
|---|---|---|
| `StatusCode` | `int` | HTTP 状态码 |
| `Code` | `int` | 服务端业务错误码；未返回或无法解析时为 `0` |
| `Message` | `string` | 服务端错误描述；缺失时回退为 HTTP 状态说明 |

可通过捕获 `ApiException` 获取具体错误码并自行处理（例如遇到 `8304` 频率超限时退避重试）：

```csharp
try
{
    await client.appList();
}
catch (ApiException ex) when (ex.Code == 8304)
{
    // 接口请求频率超限，按业务需要退避后重试
}
```

## 本地开发与测试

1. 运行离线单元测试（不依赖线上环境与真实 ApiKey）：

```shell
cd csharp
dotnet test --filter "Category=Unit"
```

2. 运行真实接口集成测试：
   - 修改 `src/base/Global.cs` 中的 `ApiKey`、`Host`，以及测试专用的 `AppId`、`EntryId`（普通表单）、`WorkflowEntryId`（流程表单）。
   - 流程专项操作（转交、加签、撤回）、外部用户、集成部门与部门全量导入用例需按实际环境在对应测试文件中填写配置（未配置项会由 xUnit 自动标记为已跳过）。
   - 在 `csharp/test` 目录执行 `dotnet test`（或使用 `--filter "FullyQualifiedName~FormDataTest"` 运行指定测试类）。
