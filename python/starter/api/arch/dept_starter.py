from jiandaoyun_api_demo.model.dept.dept_create_param import DeptCreateParam
from jiandaoyun_api_demo.constants.http_constant import HttpConstant
from jiandaoyun_api_demo.api.arch.dept import DeptApiClient

deptApiClient = DeptApiClient(HttpConstant.API_KEY, HttpConstant.HOST)

deptName = 'python-v6-name-'
parentNo = 1
deptNo = 14329

# 以下两项依赖特定企业模式或会产生全量覆盖影响，默认留空跳过，按需配置后再运行：
# 1. integrate_id：仅集成模式通讯录支持，请填写钉钉、企业微信等第三方平台的真实部门 ID（与简道云部门编号 deptNo 不同）
# 2. import_departments：全量导入部门会以 dept_no 为主键覆盖企业部门树，请在测试专用企业配置完整部门列表后再开启
DEPT_EXAMPLE_CONFIG = {
    'integrate_id': '',
    'import_departments': [],
}


#  测试创建部门
def deptCreate():
    dept_create_param = DeptCreateParam(deptName + str(deptNo))
    dept_create_param.setDeptNo(deptNo)
    dept_create_param.setParentNo(parentNo)
    result = deptApiClient.deptCreate(dept_create_param)
    print('dept_create result:', result)


# 测试部门列表
def deptList():
    result = deptApiClient.deptList(parentNo, True)
    print('deptList result:', result)


# 测试 更新部门
def deptUpdate():
    result = deptApiClient.deptUpdate(deptNo, 'python-update')
    print('deptUpdate result:', result)


# 测试 获取部门主管列表
def deptManagerGet():
    result = deptApiClient.deptManagerGet(deptNo)
    print('deptManagerGet result:', result)


# 测试 设置部门主管
def deptManagerUpdate():
    result = deptApiClient.deptManagerUpdate(deptNo, [])
    print('deptManagerUpdate result:', result)


# 根据部门编号 删除部门
def deptDelete():
    result = deptApiClient.deptDelete(deptNo)
    print('deptDelete result:', result)


# 测试 根据集成模式通讯录的部门ID获取部门编号（仅集成模式可用）
def deptByIntegrateId():
    integrate_id = DEPT_EXAMPLE_CONFIG['integrate_id'].strip()
    if not integrate_id:
        print('deptByIntegrateId skipped: 仅集成通讯录模式支持，请先配置 DEPT_EXAMPLE_CONFIG["integrate_id"]')
        return
    result = deptApiClient.deptByIntegrateId(integrate_id)
    print('deptByIntegrateId result:', result)


# 测试 批量导入部门（全量导入会覆盖企业部门树）
def departmentImport():
    departments = DEPT_EXAMPLE_CONFIG['import_departments']
    if not departments:
        print('departmentImport skipped: 全量导入部门会覆盖企业部门树，请先配置 DEPT_EXAMPLE_CONFIG["import_departments"]')
        return
    result = deptApiClient.departmentImport(departments)
    print('departmentImport result:', result)


if __name__ == '__main__':
    deptCreate()
    deptList()
    deptUpdate()
    deptManagerGet()
    deptManagerUpdate()
    deptDelete()
    departmentImport()
    deptByIntegrateId()
