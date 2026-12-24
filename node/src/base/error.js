/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import http from 'http';

export class APIError extends Error {
    constructor(statusCode, code, message) {
        super(message);
        this.name = 'APIError';
        this.statusCode = statusCode;
        this.code = code;
    }
}

/**
 * 从 HTTP 状态码和响应体构造 APIError
 * @param { number } statusCode - HTTP 状态码
 * @param { any } data - 响应正文
 * @param { string } [statusText] - HTTP 状态说明
 * @returns { APIError }
 */
export function createAPIError(statusCode, data, statusText) {
    let parsed = data;
    if (typeof data === 'string' && data.trim() !== '') {
        try {
            parsed = JSON.parse(data);
        } catch (_) {
            parsed = null;
        }
    }

    let code = 0;
    let message = '';
    if (parsed && typeof parsed === 'object' && !Array.isArray(parsed)) {
        if (Number.isInteger(parsed.code)) {
            code = parsed.code;
        }
        if (typeof parsed.msg === 'string') {
            message = parsed.msg.trim();
        }
    }

    if (!message) {
        message = statusText || http.STATUS_CODES[statusCode] || '';
    }
    return new APIError(statusCode, code, message);
}
