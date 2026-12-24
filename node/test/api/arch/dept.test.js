/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/05/18
 */

import { DeptApiClient } from '../../../src/api/arch/dept';
import { API_KEY, HOST } from '../../../src/constants/http_constant';

export const deptTest = 'deptTest';

let deptNo;

// 以下两项依赖特定企业模式或会产生全量覆盖影响，默认留空跳过，按需配置后再运行：
// 1. integrateId：仅集成模式通讯录可用，填写第三方集成部门 ID
// 2. importDepartments：全量导入部门会以 dept_no 为主键覆盖企业部门树，请在测试专用企业配置完整部门列表后再开启
const deptExampleConfig = {
    integrateId: '',
    importDepartments: []
};

describe('dept api test', () => {
    const api = new DeptApiClient(API_KEY, HOST, 'v6');

    test('deptCreate', async () => {
        const dept = await api.deptCreate('Demo研发部门', {});
        console.log('deptCreate result:' + JSON.stringify(dept));
        expect(dept['department']).toBeTruthy();
        deptNo = dept['department']['dept_no'];
    });

    test('deptList', async () => {
        const deptList = await api.deptList(deptNo, {
            hasChild: true
        });
        console.log('deptList result:' + JSON.stringify(deptList));
        expect(deptList.departments).toBeTruthy();
    });

    test('deptUpdate', async () => {
        const name = 'Demo测试部门';
        const dept = await api.deptUpdate(deptNo, { name });
        console.log('deptUpdate result:' + JSON.stringify(dept));
        expect(dept['department']['dept_no']).toEqual(deptNo);
        expect(dept['department']['name']).toEqual(name);
    });

    test('deptManagerGet', async () => {
        const managers = await api.deptManagerGet(deptNo);
        console.log('deptManagerGet result:' + JSON.stringify(managers));
        expect(Array.isArray(managers.dept_managers)).toBe(true);
    });

    test('deptManagerUpdate', async () => {
        const managers = await api.deptManagerUpdate(deptNo, []);
        console.log('deptManagerUpdate result:' + JSON.stringify(managers));
        expect(Array.isArray(managers.dept_managers)).toBe(true);
    });

    test('deptDelete', async () => {
        const response = await api.deptDelete(deptNo);
        console.log('deptDelete result:' + JSON.stringify(response));
        expect(response.status).toEqual('success');
    });

    const runIfIntegrateId = deptExampleConfig.integrateId ? test : test.skip;
    runIfIntegrateId('deptByIntegrateId', async () => {
        const response = await api.deptByIntegrateId(deptExampleConfig.integrateId);
        console.log('deptByIntegrateId result:' + JSON.stringify(response));
        expect(response['department']).toBeTruthy();
    });

    const runIfImportDepts = deptExampleConfig.importDepartments.length > 0 ? test : test.skip;
    runIfImportDepts('departmentImport', async () => {
        const response = await api.departmentImport(deptExampleConfig.importDepartments);
        console.log('departmentImport result:' + JSON.stringify(response));
        expect(response.status).toEqual('success');
    });
});
