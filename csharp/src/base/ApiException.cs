/**
* Copyright (c) 2015-2026, FineX, All Rights Reserved.
*/

using System;
using System.Net;
using System.Text.Json;

namespace Src.Base;

public class ApiException : Exception
{
    public int StatusCode { get; }
    public int Code { get; }

    public ApiException(int statusCode, int code, string message)
        : base(message)
    {
        StatusCode = statusCode;
        Code = code;
    }

    public static ApiException FromResponse(HttpStatusCode statusCode, string? body, string? reasonPhrase = null)
    {
        int status = (int)statusCode;
        int code = 0;
        string? message = null;

        if (!string.IsNullOrWhiteSpace(body))
        {
            try
            {
                using JsonDocument doc = JsonDocument.Parse(body);
                if (doc.RootElement.ValueKind == JsonValueKind.Object)
                {
                    if (doc.RootElement.TryGetProperty("code", out JsonElement codeEl)
                        && codeEl.ValueKind == JsonValueKind.Number
                        && codeEl.TryGetInt32(out int parsedCode))
                    {
                        code = parsedCode;
                    }

                    if (doc.RootElement.TryGetProperty("msg", out JsonElement msgEl)
                        && msgEl.ValueKind == JsonValueKind.String)
                    {
                        message = msgEl.GetString()?.Trim();
                    }
                }
            }
            catch (JsonException)
            {
                // 非 JSON 响应体时回退到 HTTP 状态说明
            }
        }

        if (string.IsNullOrWhiteSpace(message))
        {
            message = !string.IsNullOrWhiteSpace(reasonPhrase)
                ? reasonPhrase.Trim()
                : statusCode.ToString();
        }

        return new ApiException(status, code, message);
    }
}
