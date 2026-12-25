/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/
using System.Net;
using System.Text;
using Src.Base;

namespace Test;

public class MockHttpMessageHandler : HttpMessageHandler
{
    private readonly Func<HttpRequestMessage, string?, HttpResponseMessage> handler;

    public List<(string Method, string Url, string? AuthHeader, string? Body)> CapturedRequests { get; } = new();

    public MockHttpMessageHandler(Func<HttpRequestMessage, string?, HttpResponseMessage> handler)
    {
        this.handler = handler;
    }

    protected override async Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken cancellationToken)
    {
        string? body = request.Content != null
            ? await request.Content.ReadAsStringAsync(cancellationToken)
            : null;
        string? auth = request.Headers.Authorization?.ToString();
        CapturedRequests.Add((request.Method.Method, request.RequestUri?.AbsoluteUri ?? "", auth, body));
        return handler(request, body);
    }
}

[Trait("Category", "Unit")]
public class ApiClientUnitTest
{
    [Fact]
    public void TestBuildQueryIncludesValueAndUrlEncodes()
    {
        var parameters = new Dictionary<string, string>
        {
            { "name", "hello world" },
            { "filter", "a=1&b=测试" },
            { "emptyValue", "" },
            { "", "emptyKey" }
        };

        string query = ApiClient.BuildQuery(parameters);
        Assert.Equal("name=hello%20world&filter=a%3D1%26b%3D%E6%B5%8B%E8%AF%95", query);
        Assert.Equal("", ApiClient.BuildQuery(null));
        Assert.Equal("", ApiClient.BuildQuery(new Dictionary<string, string>()));
    }

    [Fact]
    public void TestBuildEndpointUrlNormalizesSlashes()
    {
        Assert.Equal(
            "https://api.jiandaoyun.com/api/v6/corp/department/list",
            ApiClient.BuildEndpointUrl("https://api.jiandaoyun.com/api", "v6", "corp/department/list"));
        Assert.Equal(
            "https://api.jiandaoyun.com/api/v6/corp/department/list",
            ApiClient.BuildEndpointUrl("https://api.jiandaoyun.com/api/", "/v6/", "/corp/department/list"));
        Assert.Equal(
            "https://api.jiandaoyun.com/api/app/list",
            ApiClient.BuildEndpointUrl("https://api.jiandaoyun.com/api/", "", "/app/list"));
    }

    [Fact]
    public void TestApiExceptionFromResponseJsonAndNonJson()
    {
        ApiException jsonErr = ApiException.FromResponse(
            HttpStatusCode.BadRequest,
            "{\"code\":8304,\"msg\":\"Request frequency exceeds limit\"}",
            "Bad Request");
        Assert.Equal(400, jsonErr.StatusCode);
        Assert.Equal(8304, jsonErr.Code);
        Assert.Equal("Request frequency exceeds limit", jsonErr.Message);

        ApiException htmlErr = ApiException.FromResponse(
            HttpStatusCode.BadGateway,
            "<html><body>502 Bad Gateway</body></html>",
            "Bad Gateway");
        Assert.Equal(502, htmlErr.StatusCode);
        Assert.Equal(0, htmlErr.Code);
        Assert.Equal("Bad Gateway", htmlErr.Message);

        ApiException emptyErr = ApiException.FromResponse(HttpStatusCode.InternalServerError, "", null);
        Assert.Equal(500, emptyErr.StatusCode);
        Assert.Equal(0, emptyErr.Code);
        Assert.Equal("InternalServerError", emptyErr.Message);
    }

    [Fact]
    public async Task TestDoRequestSuccessAndEmptyBodyAndQuery()
    {
        var mockHandler = new MockHttpMessageHandler((req, body) =>
        {
            if (req.RequestUri!.AbsolutePath.EndsWith("/empty"))
            {
                return new HttpResponseMessage(HttpStatusCode.OK)
                {
                    Content = new StringContent("", Encoding.UTF8, "application/json")
                };
            }
            return new HttpResponseMessage(HttpStatusCode.OK)
            {
                Content = new StringContent("{\"status\":\"success\"}", Encoding.UTF8, "application/json")
            };
        });

        var client = new ApiClient("https://api.jiandaoyun.com/api/", "test-key", "v5")
        {
            HttpClient = new HttpClient(mockHandler)
        };

        var res = await client.doRequest(new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "/app/list" },
            { "query", new Dictionary<string, string> { { "k", "v 1" } } },
            { "payload", new Dictionary<string, object>() }
        });

        Assert.NotNull(res);
        Assert.Equal("success", res!.Value.GetProperty("status").GetString());
        Assert.Single(mockHandler.CapturedRequests);
        Assert.Equal("POST", mockHandler.CapturedRequests[0].Method);
        Assert.Equal("https://api.jiandaoyun.com/api/v5/app/list?k=v%201", mockHandler.CapturedRequests[0].Url);
        Assert.Equal("Bearer test-key", mockHandler.CapturedRequests[0].AuthHeader);
        Assert.Equal("{}", mockHandler.CapturedRequests[0].Body);

        var emptyRes = await client.doRequest(new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "empty" },
            { "payload", new Dictionary<string, object>() }
        });
        Assert.Null(emptyRes);
    }

    [Fact]
    public async Task TestDoRequestThrowsApiExceptionOnHttpError()
    {
        var mockHandler = new MockHttpMessageHandler((_, _) => new HttpResponseMessage(HttpStatusCode.TooManyRequests)
        {
            ReasonPhrase = "Too Many Requests",
            Content = new StringContent("{\"code\":8304,\"msg\":\"rate limit exceeded\"}", Encoding.UTF8, "application/json")
        });

        var client = new ApiClient("https://api.jiandaoyun.com/api", "test-key", "v5")
        {
            HttpClient = new HttpClient(mockHandler)
        };

        ApiException ex = await Assert.ThrowsAsync<ApiException>(() => client.doRequest(new Dictionary<string, object>
        {
            { "method", "POST" },
            { "path", "app/list" },
            { "payload", new Dictionary<string, object>() }
        }));

        Assert.Equal(429, ex.StatusCode);
        Assert.Equal(8304, ex.Code);
        Assert.Equal("rate limit exceeded", ex.Message);
    }

    private static readonly string configuredValue = "ok";
    private static readonly string emptyValue = "";
    private static readonly string[] emptyArray = Array.Empty<string>();
    private static readonly int zeroInt = 0;
    private static readonly bool disabledFlag = false;
    private static readonly bool enabledFlag = true;
    private static string EmptyProp => "";
    private static string ConfiguredProp => "ok";

    [Fact]
    public void TestRequiresConfigFactAttributeSetsSkipWhenUnconfigured()
    {
        var skippedEmpty = new RequiresConfigFactAttribute(typeof(ApiClientUnitTest), "missing string", nameof(emptyValue));
        Assert.Equal("missing string", skippedEmpty.Skip);

        var skippedArray = new RequiresConfigFactAttribute(typeof(ApiClientUnitTest), "missing array", nameof(emptyArray));
        Assert.Equal("missing array", skippedArray.Skip);

        var skippedInt = new RequiresConfigFactAttribute(typeof(ApiClientUnitTest), "missing int", nameof(zeroInt));
        Assert.Equal("missing int", skippedInt.Skip);

        var skippedBool = new RequiresConfigFactAttribute(typeof(ApiClientUnitTest), "disabled flag", nameof(disabledFlag));
        Assert.Equal("disabled flag", skippedBool.Skip);

        var skippedProp = new RequiresConfigFactAttribute(typeof(ApiClientUnitTest), "missing prop", nameof(EmptyProp));
        Assert.Equal("missing prop", skippedProp.Skip);

        var active = new RequiresConfigFactAttribute(typeof(ApiClientUnitTest), "should not skip", nameof(configuredValue), nameof(enabledFlag), nameof(ConfiguredProp));
        Assert.Null(active.Skip);
    }
}
