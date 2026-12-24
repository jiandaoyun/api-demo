/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { CorpUsageApiClient } from '../../../src/api/platform/corp_usage';
import { API_KEY, HOST } from '../../../src/constants/http_constant';

export const corpUsageTest = 'corpUsageTest';

describe('corp usage api test', () => {
    const api = new CorpUsageApiClient(API_KEY, HOST, 'v1');

    test('usageOverview', async () => {
        const overview = await api.usageOverview({});
        console.log('usageOverview result:' + JSON.stringify(overview));
        expect(overview).toBeTruthy();
        expect(overview.metrics).toBeTruthy();
    });

    test('usageAppMetrics', async () => {
        const appMetrics = await api.usageAppMetrics({
            skip: 0,
            limit: 20
        });
        console.log('usageAppMetrics result:' + JSON.stringify(appMetrics));
        expect(appMetrics).toBeTruthy();
        expect(Array.isArray(appMetrics.items)).toBe(true);
    });

    test('usageMemberMetrics', async () => {
        const memberMetrics = await api.usageMemberMetrics({
            skip: 0,
            limit: 20
        });
        console.log('usageMemberMetrics result:' + JSON.stringify(memberMetrics));
        expect(memberMetrics).toBeTruthy();
        expect(Array.isArray(memberMetrics.items)).toBe(true);
    });
});
