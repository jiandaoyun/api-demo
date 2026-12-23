/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package base

import (
	"encoding/json"
	"fmt"
	"net/http"
	"strings"
)

// APIError 服务端返回的结构化错误
type APIError struct {
	StatusCode int    `json:"-"`    // HTTP 状态码
	Code       int    `json:"code"` // 服务端业务错误码；未返回或无法解析时为 0
	Message    string `json:"msg"`  // 服务端错误描述；缺失时使用 HTTP 状态说明
}

func (e *APIError) Error() string {
	if e.Code != 0 {
		return fmt.Sprintf("request fail, status code: %d, code: %d, message: %s", e.StatusCode, e.Code, e.Message)
	}
	return fmt.Sprintf("request fail, status code: %d, message: %s", e.StatusCode, e.Message)
}

// NewAPIError 从 HTTP 状态码和响应体构造 APIError
func NewAPIError(statusCode int, body []byte) *APIError {
	apiErr := &APIError{
		StatusCode: statusCode,
	}

	if len(body) > 0 {
		if err := json.Unmarshal(body, apiErr); err != nil {
			apiErr.Code = 0
			apiErr.Message = ""
		}
	}

	apiErr.Message = strings.TrimSpace(apiErr.Message)
	if apiErr.Message == "" {
		apiErr.Message = http.StatusText(statusCode)
	}
	return apiErr
}
