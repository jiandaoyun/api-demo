/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { ExternalMemberApiClient } from '../../../src/api/arch/external_member';
import { API_KEY, HOST } from '../../../src/constants/http_constant';

export const externalMemberTest = 'externalMemberTest';

const externalUsername = '';

describe('external member api test', () => {
    const api = new ExternalMemberApiClient(API_KEY, HOST, 'v6');

    test('userInfo', async () => {
        const res = await api.userInfo(externalUsername);
        console.log('external userInfo result:' + JSON.stringify(res));
        expect(res.user).toBeTruthy();
        expect(res.user.username).toEqual(externalUsername);
    });

    test('userUpdate', async () => {
        const res = await api.userUpdate(externalUsername, {
            name: '外部小简'
        });
        console.log('external userUpdate result:' + JSON.stringify(res));
        expect(res.user).toBeTruthy();
        expect(res.user.name).toEqual('外部小简');
    });

    test('userDelete', async () => {
        const res = await api.userDelete(externalUsername);
        console.log('external userDelete result:' + JSON.stringify(res));
        expect(res.status).toEqual('success');
    });

    test('userBatchDelete', async () => {
        const res = await api.userBatchDelete([externalUsername]);
        console.log('external userBatchDelete result:' + JSON.stringify(res));
        expect(res.status).toEqual('success');
    });
});
