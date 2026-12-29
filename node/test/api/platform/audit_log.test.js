/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

import { AuditLogApiClient } from '../../../src/api/platform/audit_log';
import { API_KEY, HOST } from '../../../src/constants/http_constant';

export const auditLogTest = 'auditLogTest';

describe('audit log api test', () => {
    const api = new AuditLogApiClient(API_KEY, HOST, 'v1');
    let auditDomain = 'login';

    test('auditLogDomains', async () => {
        const domains = await api.auditLogDomains();
        console.log('auditLogDomains result:' + JSON.stringify(domains));
        expect(domains).toBeTruthy();
        expect(Array.isArray(domains.domains)).toBe(true);
        if (domains.domains.length > 0) {
            auditDomain = domains.domains[0].domain;
        }
    });

    test('auditLogList', async () => {
        const end = new Date();
        const start = new Date(end);
        start.setUTCDate(end.getUTCDate() - 7);
        const list = await api.auditLogList(
            auditDomain,
            {
                start: start.toISOString(),
                end: end.toISOString()
            },
            {
                limit: 20
            }
        );
        console.log('auditLogList result:' + JSON.stringify(list));
        expect(list).toBeTruthy();
        expect(Array.isArray(list.items)).toBe(true);
    });
});
