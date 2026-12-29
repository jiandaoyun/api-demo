/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package base

import (
	"errors"
	"net/http"
	"testing"

	"github.com/stretchr/testify/assert"
)

func TestNewAPIError(t *testing.T) {
	t.Run("standard json error", func(t *testing.T) {
		var err error = NewAPIError(http.StatusBadRequest, []byte(`{"code":8304,"msg":"接口请求频率超限"}`))
		var apiErr *APIError
		assert.True(t, errors.As(err, &apiErr))
		assert.Equal(t, http.StatusBadRequest, apiErr.StatusCode)
		assert.Equal(t, 8304, apiErr.Code)
		assert.Equal(t, "接口请求频率超限", apiErr.Message)
		assert.Equal(t, "request fail, status code: 400, code: 8304, message: 接口请求频率超限", apiErr.Error())
	})

	t.Run("non-json body falls back to code 0 and status text", func(t *testing.T) {
		apiErr := NewAPIError(http.StatusBadGateway, []byte(`<html>502 Bad Gateway</html>`))
		assert.Equal(t, http.StatusBadGateway, apiErr.StatusCode)
		assert.Equal(t, 0, apiErr.Code)
		assert.Equal(t, http.StatusText(http.StatusBadGateway), apiErr.Message)
		assert.Equal(t, "request fail, status code: 502, message: Bad Gateway", apiErr.Error())
	})
}
