# fxpub-api-demo/go

简道云 openApi 调用示例 golang 版本

## 环境要求

* 最低支持版本：`Go 1.17+`
* 当前开发验证环境：`Go 1.27`

## 安装

```shell
go get github.com/jiandaoyun/api-demo/go@latest
```

## 目录结构

* `api/jdy`：应用、表单、表单数据、文件、流程相关 API
* `api/arch`：部门、成员、外部用户、角色、角色组、企业互联相关 API
* `api/platform`：资源用量、审计日志等平台管理 API
* `base`：公共请求基类（`ApiClient`）、全局限流器（`Limiter`）与结构化错误（`APIError`）
* `model`：请求与响应数据模型

## 快速开始

### 鉴权配置与最小调用示例

在简道云开放平台获取 `ApiKey` 后，初始化对应模块的客户端即可发起调用。`Version` 为空时默认使用该客户端支持的最新版本，也可按需指定历史兼容版本。

```go
package main

import (
	"errors"
	"fmt"
	"log"

	"github.com/jiandaoyun/api-demo/go/api/jdy"
	"github.com/jiandaoyun/api-demo/go/base"
)

func main() {
	client := &jdy.AppApiClient{
		ApiClient: &base.ApiClient{
			Host:   "https://api.jiandaoyun.com/api",
			ApiKey: "YOUR_API_KEY",
		},
	}

	appList, err := client.AppList(map[string]interface{}{
		"skip":  0,
		"limit": 10,
	})
	if err != nil {
		var apiErr *base.APIError
		if errors.As(err, &apiErr) {
			log.Fatalf("API error: status=%d code=%d msg=%s", apiErr.StatusCode, apiErr.Code, apiErr.Message)
		}
		log.Fatal(err)
	}

	fmt.Println(base.JsonIndentString(appList))
}
```

## 限流与错误处理

### 限流说明

* 公共请求层保留全局默认限流器 `base.DefaultLimiter`，默认限制为 **50 次/秒**。
* 本示例 **未实现接口级限流，也不会自动重试**。各接口的实际频率限制以简道云开放平台文档为准，针对低频接口、分页拉取或高并发场景，请调用方自行控制请求速率。

### 结构化错误（`APIError`）

当服务端返回非 `2xx` HTTP 状态码时，客户端会返回 `*base.APIError`，包含以下字段：

| 字段 | 类型 | 说明 |
|---|---|---|
| `StatusCode` | `int` | HTTP 状态码 |
| `Code` | `int` | 服务端业务错误码；未返回或无法解析时为 `0` |
| `Message` | `string` | 服务端错误描述；缺失时回退为 HTTP 状态说明 |

可通过 `errors.As` 获取具体错误码并自行处理（例如遇到 `8304` 频率超限时退避重试）：

```go
var apiErr *base.APIError
if errors.As(err, &apiErr) {
	if apiErr.Code == 8304 {
		// 接口请求频率超限，按业务需要退避后重试
	}
}
```

## 运行测试

1. 在 `base/api_client.go` 中配置测试环境的 `ApiKey` 和 `Host`（部分用例还需按实际环境填写对应测试文件中的 `AppId`、`EntryId` 等参数）。
2. 运行测试：

```shell
# 运行基础组件单元测试（不依赖线上环境）
go test -v ./base

# 运行指定接口测试
go test -v ./api/jdy -run TestApplicationApi

# 运行全部测试
go test -v ./...
```
