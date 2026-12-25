# fxpub-api-demo/java

简道云 openApi 调用示例 java 版本。

## 环境要求

* 最低支持版本：`JDK 8+`（`pom.xml` 编译目标保持 Java 1.8 兼容）
* 当前开发验证环境：`JDK 17 / JDK 21` + `Maven 3.x`

## 目录结构

* `src/main/java/api/jdy`：应用、表单、表单数据、文件、流程相关 API
* `src/main/java/api/arch`：部门、成员、外部用户、角色、角色组、企业互联相关 API
* `src/main/java/api/platform`：资源用量、审计日志等平台管理 API
* `src/main/java/constants`：接口路径与测试环境常量
* `src/main/java/model`：公共请求基类（`ApiClient`）、结构化错误（`APIException`）与请求参数实体
* `src/main/java/util`：全局限流工具类（`LimitUtil`）
* `src/starter/java`：真实接口联调示例启动类
* `src/test/java`：JUnit 5 单元测试

## 快速开始

### 鉴权配置与最小调用示例

在简道云开放平台获取 `API_KEY` 后，初始化对应模块的客户端即可发起调用。接口方法的 `version` 参数传 `null` 时默认使用该客户端支持的最新版本，也可按需显式指定支持的旧版本。

```java
import api.jdy.AppApiClient;
import constants.HttpConstant;
import model.base.PageBaseParam;
import model.http.APIException;

import java.util.Map;

public class QuickStart {
    public static void main(String[] args) throws Exception {
        AppApiClient client = new AppApiClient("YOUR_API_KEY", HttpConstant.HOST);
        PageBaseParam param = new PageBaseParam();
        param.setSkip(0);
        param.setLimit(10);

        try {
            Map<String, Object> appList = client.appList(param, null);
            System.out.println(appList);
        } catch (APIException e) {
            System.err.printf("API error: status=%d code=%d msg=%s%n",
                    e.getStatusCode(), e.getCode(), e.getMessage());
        }
    }
}
```

## 限流与错误处理

### 限流与超时说明

* 公共请求层保留全局默认限流器 `LimitUtil`，默认限制为 **50 次/秒**；普通接口请求默认超时时间为 **5 秒**，并启用默认 HTTPS 证书校验。
* 本示例 **未实现接口级限流，也不会自动重试**。各接口的实际频率限制以简道云开放平台文档为准，针对低频接口、分页拉取或高并发场景，请调用方自行控制请求速率。

### 结构化错误（`APIException`）

当服务端返回 HTTP 状态码 `>= 400` 时，客户端会抛出 `APIException`（继承自 `RuntimeException`），包含以下方法：

| 方法 | 返回类型 | 说明 |
|---|---|---|
| `getStatusCode()` | `int` | HTTP 状态码 |
| `getCode()` | `int` | 服务端业务错误码；未返回或无法解析时为 `0` |
| `getMessage()` | `String` | 服务端错误描述；缺失时回退为 HTTP 状态说明 |

可通过捕获 `APIException` 获取具体错误码并自行处理（例如遇到 `8304` 频率超限时退避重试）：

```java
try {
    client.appList(param, null);
} catch (APIException e) {
    if (e.getCode() == 8304) {
        // 接口请求频率超限，按业务需要退避后重试
    }
}
```

## 本地开发与测试

1. 运行全部单元测试（不依赖线上环境）：

```shell
cd java
mvn test
```

2. 运行单个测试类：

```shell
mvn test -Dtest=WorkflowApiClientTest
```

3. 运行真实接口联调示例：
   - 修改 `src/main/java/constants/HttpConstant.java` 中的 `API_KEY`、`HOST`、`APP_ID`、`ENTRY_ID`、`WORK_FLOW_ENTRY_ID`（部分 starter 还需按实际环境填写对应配置，如流程节点转交人、外部用户编号、集成部门 ID）。
   - 在 IDE 中运行 `src/starter/java` 下对应的 `*Starter` 类即可。
