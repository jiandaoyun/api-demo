/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/05/20
 */

import { limiterTest } from './base/limiter.test';
import { errorTest } from './base/error.test';
import { deptTest } from './api/arch/dept.test';
import { memberTest } from './api/arch/member.test';
import { externalMemberTest } from './api/arch/external_member.test';
import { roleTest } from './api/arch/role.test';
import { roleGroupTest } from './api/arch/role_group.test';
import { corpCoopTest } from './api/arch/corp_coop.test';
import { appTest } from './api/jdy/app.test';
import { formTest } from './api/jdy/form.test';
import { formDataTest } from './api/jdy/form_data.test';
import { fileTest } from './api/jdy/file.test';
import { workflowTest } from './api/jdy/workflow.test';
import { corpUsageTest } from './api/platform/corp_usage.test';
import { auditLogTest } from './api/platform/audit_log.test';

describe('main test', () => {
    test('load', () => {
        console.log(limiterTest);
        console.log(errorTest);
        console.log(deptTest);
        console.log(memberTest);
        console.log(externalMemberTest);
        console.log(roleTest);
        console.log(roleGroupTest);
        console.log(corpCoopTest);
        console.log(appTest);
        console.log(formTest);
        console.log(formDataTest);
        console.log(fileTest);
        console.log(workflowTest);
        console.log(corpUsageTest);
        console.log(auditLogTest);
    });
});
