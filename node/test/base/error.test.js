/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { APIError, createAPIError } from '../../src/base/error';

export const errorTest = 'errorTest';

describe('APIError test', () => {
    test('standard json error', () => {
        const err = createAPIError(400, { code: 8304, msg: '接口请求频率超限' }, 'Bad Request');
        expect(err).toBeInstanceOf(Error);
        expect(err).toBeInstanceOf(APIError);
        expect(err.name).toEqual('APIError');
        expect(err.statusCode).toEqual(400);
        expect(err.code).toEqual(8304);
        expect(err.message).toEqual('接口请求频率超限');
    });

    test('non-json body falls back to code 0 and status text', () => {
        const err = createAPIError(502, '<html>502 Bad Gateway</html>');
        expect(err.statusCode).toEqual(502);
        expect(err.code).toEqual(0);
        expect(err.message).toEqual('Bad Gateway');
    });
});
