/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/05/18
 */

import { ApiClient } from '../../base/api_client';
import { DEPT_BASE_PATH } from '../../constants/http_constant';

export class DeptApiClient extends ApiClient {
    validVersions = ['v5', 'v6'];
    defaultVersion = 'v6';

    /**
     * check version
     */
    async doRequest(options) {
        if (!this.validVersions.includes(this.version)) {
            this.version = this.defaultVersion;
        }
        return super.doRequest(options);
    }

    /**
     * （递归）获取部门列表
     */
    async deptList(deptNo, options = {}) {
        const hasChild = options?.hasChild ?? options?.has_child;
        return await this.doRequest({
            method: 'POST',
            path: DEPT_BASE_PATH + 'list',
            payload: {
                dept_no: deptNo,
                has_child: hasChild
            }
        });
    }

    /**
     * 创建部门
     */
    async deptCreate(name, options = {}) {
        const parentNo = options?.parentNo ?? options?.parent_no;
        const deptNo = options?.deptNo ?? options?.dept_no;
        return await this.doRequest({
            method: 'POST',
            path: DEPT_BASE_PATH + 'create',
            payload: {
                name,
                parent_no: parentNo,
                dept_no: deptNo
            }
        });
    }

    /**
     * 更新部门
     */
    async deptUpdate(dept_no, options = {}) {
        const payload = typeof options === 'string'
            ? { dept_no, name: options }
            : { ...options, dept_no };
        return await this.doRequest({
            method: 'POST',
            path: DEPT_BASE_PATH + 'update',
            payload
        });
    }

    /**
     * 删除部门
     */
    async deptDelete(dept_no) {
        return await this.doRequest({
            version: 'v5',
            method: 'POST',
            path: DEPT_BASE_PATH + 'delete',
            payload: {
                dept_no
            }
        });
    }

    /**
     * 根据集成模式通讯录的部门ID获取部门编号
     */
    async deptByIntegrateId(integrateId) {
        return await this.doRequest({
            method: 'POST',
            path: DEPT_BASE_PATH + 'dept_no/get',
            payload: {
                integrate_id: integrateId
            }
        });
    }

    /**
     * 批量导入部门
     */
    async departmentImport(departments) {
        return await this.doRequest({
            version: 'v5',
            method: 'POST',
            path: DEPT_BASE_PATH + 'import',
            payload: {
                departments
            }
        });
    }

    /**
     * 获取部门主管列表（v6）
     */
    async deptManagerGet(dept_no) {
        return await this.doRequest({
            version: 'v6',
            method: 'POST',
            path: DEPT_BASE_PATH + 'manager/get',
            payload: {
                dept_no
            }
        });
    }

    /**
     * 设置部门主管（v6）
     */
    async deptManagerUpdate(dept_no, managers) {
        return await this.doRequest({
            version: 'v6',
            method: 'POST',
            path: DEPT_BASE_PATH + 'manager/update',
            payload: {
                dept_no,
                managers
            }
        });
    }
}
