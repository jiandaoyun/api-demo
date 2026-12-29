/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/15
*/
using Src.Api.Arch;
using Src.Base;

namespace Test;

[Collection("Dept")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class DeptTest
{
    public static long deptNo = long.MinValue;

    // 以下两项依赖特定企业模式或会产生全量覆盖影响，默认留空跳过，按需配置后再运行：
    // 1. integrateId：仅集成模式通讯录可用，填写第三方集成部门 ID
    // 2. importDepartments：全量导入部门会以 dept_no 为主键覆盖企业部门树，请在测试专用企业配置完整部门列表后再开启
    private static readonly string integrateId = "";
    private static readonly IDictionary<string, object>[] importDepartments = Array.Empty<IDictionary<string, object>>();

    private static DeptApiClient api = new DeptApiClient(Global.Host, Global.ApiKey);

    [Fact]
    public async Task Test1()
    {
        var dept = await api.deptCreate("Demo研发部门", new Dictionary<string, object>());
        Assert.True(dept != null);
        Console.WriteLine(dept);
        deptNo = dept.Value.GetProperty("department").GetProperty("dept_no").GetInt64();
    }

    [Fact]
    public async Task Test2()
    {
        var dept = await api.deptUpdate(deptNo, "Demo测试部门");
        Assert.True(dept != null);
        Assert.Equal(deptNo, dept.Value.GetProperty("department").GetProperty("dept_no").GetInt64());
        Assert.Equal("Demo测试部门", dept.Value.GetProperty("department").GetProperty("name").GetString());
        Console.WriteLine(dept);
    }

    [Fact]
    public async Task Test3()
    {
        var option = new Dictionary<string, object>
        {
            { "has_child", true }
        };
        var deptList = await api.deptList(deptNo, option);
        Assert.True(deptList != null);
        Console.WriteLine(deptList);
    }

    [Fact]
    public async Task Test4()
    {
        var managers = await api.deptManagerGet(deptNo);
        Assert.True(managers != null);
        Console.WriteLine(managers);
    }

    [Fact]
    public async Task Test5()
    {
        var managers = await api.deptManagerUpdate(deptNo, Array.Empty<string>());
        Assert.True(managers != null);
        Console.WriteLine(managers);
    }

    [Fact]
    public async Task Test6()
    {
        var response = await api.deptDelete(deptNo);
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
    }

    [RequiresConfigFact(typeof(DeptTest), "仅集成模式通讯录可用，未配置 integrateId，跳过 deptByIntegrateId", nameof(integrateId))]
    public async Task Test7()
    {
        var response = await api.deptByIntegrateId(integrateId);
        Assert.True(response != null);
        Console.WriteLine(response);
    }

    [RequiresConfigFact(typeof(DeptTest), "全量导入部门会覆盖企业部门树，未配置 importDepartments，跳过 departmentImport", nameof(importDepartments))]
    public async Task Test8()
    {
        var response = await api.departmentImport(importDepartments);
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
        Console.WriteLine(response);
    }
}