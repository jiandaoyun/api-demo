/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/05/31
*/

using System.Text;
using System.Text.Json;
using System.Net.Http.Json;

namespace Src.Base;

public class ApiClient
{
    private readonly string host;
    private readonly string apiKey;
    protected string version;

    public HttpClient HttpClient { get; set; } = Global.DefaultHttpClient;

    public ApiClient(string host, string apiKey, string version = "")
    {
        this.host = host;
        this.apiKey = apiKey;
        this.version = version;
    }

    public async Task<JsonElement?> doRequest(IDictionary<string, object> option)
    {
        // 参数获取
        string? version = this.version;
        if (option.TryGetValue("version", out object? versionObj) && versionObj is string optVersion && !string.IsNullOrEmpty(optVersion))
        {
            version = optVersion;
        }

        string method = (option.TryGetValue("method", out object? methodObj) ? methodObj as string : null) ?? "POST";
        string path = (option.TryGetValue("path", out object? pathObj) ? pathObj as string : null) ?? "";

        IDictionary<string, object>? payload = null;
        if (option.TryGetValue("payload", out object? payloadObj))
        {
            payload = payloadObj as IDictionary<string, object>;
        }

        IDictionary<string, string>? query = null;
        if (option.TryGetValue("query", out object? queryObj))
        {
            query = queryObj as IDictionary<string, string>;
        }

        // 创建 request（统一处理 host、version、path 的斜杠）
        string url = BuildRequestUrl(BuildEndpointUrl(this.host, version, path), BuildQuery(query));
        using HttpRequestMessage request = new HttpRequestMessage(new HttpMethod(method.ToUpperInvariant()), url);
        request.Headers.Add("Authorization", $"Bearer {this.apiKey}");
        if (payload != null)
        {
            request.Content = JsonContent.Create(payload);
        }

        // 频率校验
        Global.DefaultLimiter.TryBeforeRun();

        // 发起 http 请求
        using HttpResponseMessage response = await this.HttpClient.SendAsync(request);
        string body = await response.Content.ReadAsStringAsync();
        if (!response.IsSuccessStatusCode)
        {
            throw ApiException.FromResponse(response.StatusCode, body, response.ReasonPhrase);
        }

        if (string.IsNullOrWhiteSpace(body))
        {
            return null;
        }

        return JsonSerializer.Deserialize<JsonElement>(body);
    }

    public static string BuildEndpointUrl(string host, string? version, string? path)
    {
        string normalizedHost = (host ?? "").TrimEnd('/');
        string normalizedVersion = (version ?? "").Trim('/');
        string normalizedPath = (path ?? "").TrimStart('/');

        if (string.IsNullOrEmpty(normalizedVersion))
        {
            return $"{normalizedHost}/{normalizedPath}";
        }

        return $"{normalizedHost}/{normalizedVersion}/{normalizedPath}";
    }

    public static string BuildQuery(IDictionary<string, string>? parameters)
    {
        if (parameters == null || parameters.Count == 0)
        {
            return "";
        }

        StringBuilder query = new StringBuilder();
        bool hasParam = false;

        foreach (KeyValuePair<string, string> kv in parameters)
        {
            string name = kv.Key;
            string value = kv.Value;
            if (!string.IsNullOrEmpty(name) && !string.IsNullOrEmpty(value))
            {
                if (hasParam)
                {
                    query.Append("&");
                }

                query.Append(Uri.EscapeDataString(name));
                query.Append("=");
                query.Append(Uri.EscapeDataString(value));
                hasParam = true;
            }
        }

        return query.ToString();
    }

    public static string BuildRequestUrl(string path, params string[] queries)
    {
        if (queries == null || queries.Length == 0)
        {
            return path;
        }

        StringBuilder newUrl = new StringBuilder(path);
        bool hasQuery = path.Contains("?");
        bool hasPrepend = path.EndsWith("?") || path.EndsWith("&");

        foreach (string query in queries)
        {
            if (!string.IsNullOrEmpty(query))
            {
                if (!hasPrepend)
                {
                    if (hasQuery)
                    {
                        newUrl.Append("&");
                    }
                    else
                    {
                        newUrl.Append("?");
                        hasQuery = true;
                    }
                }
                newUrl.Append(query);
                hasPrepend = false;
            }
        }
        return newUrl.ToString();
    }
}