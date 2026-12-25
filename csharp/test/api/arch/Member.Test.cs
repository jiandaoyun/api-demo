/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/14
*/
using Src.Api.Arch;
using Src.Base;

namespace Test;

[Collection("Member")]
[TestCaseOrderer("XUnit.Project.Orderers.AlphabeticalOrderer", "Test")]
public class MemberTest
{
    public static string username = "";
    public static long rootDeptNo = 1;

    private static MemberApiClient api = new MemberApiClient(Global.Host, Global.ApiKey);

    [Fact]
    public async Task Test1()
    {
        var option = new Dictionary<string, object>
        {
            { "has_child", true }
        };
        var deptMemberList = await api.deptMemberList(rootDeptNo, option);
        Assert.True(deptMemberList != null);
        Console.WriteLine(deptMemberList);
    }

    [Fact]
    public async Task Test2()
    {
        var option = new Dictionary<string, object>
        {
            { "username", "jiandaoyun" }
        };
        var user = await api.userCreate("小云", option);
        Assert.True(user != null);
        Assert.Equal("小云", user.Value.GetProperty("user").GetProperty("name").GetString());
        Assert.Equal("jiandaoyun", user.Value.GetProperty("user").GetProperty("username").GetString());
        Console.WriteLine(user);
        username = user.Value.GetProperty("user").GetProperty("username").GetString() ?? "";
    }

    [Fact]
    public async Task Test3()
    {
        var user = await api.userInfo(username);
        Assert.True(user != null);
        Assert.Equal("小云", user.Value.GetProperty("user").GetProperty("name").GetString());
        Assert.Equal("jiandaoyun", user.Value.GetProperty("user").GetProperty("username").GetString());
        Console.WriteLine(user);
    }

    [Fact]
    public async Task Test4()
    {
        var option = new Dictionary<string, object>
        {
            { "name", "小简" }
        };
        var user = await api.userUpdate(username, option);
        Assert.True(user != null);
        Assert.Equal("小简", user.Value.GetProperty("user").GetProperty("name").GetString());
        Assert.Equal("jiandaoyun", user.Value.GetProperty("user").GetProperty("username").GetString());
        Console.WriteLine(user);
    }

    [Fact]
    public async Task Test5()
    {
        var fields = await api.userFieldList();
        Assert.True(fields != null);
        Console.WriteLine(fields);
    }

    [Fact]
    public async Task Test6()
    {
        var response = await api.userDelete(username);
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
    }

    [Fact]
    public async Task Test7()
    {
        string[] usernames = { username };
        var response = await api.userBatchDelete(usernames);
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
    }

    [Fact]
    public async Task Test8()
    {
        IDictionary<string, object>[] users = Array.Empty<IDictionary<string, object>>();
        var response = await api.userImport(users);
        Assert.True(response != null);
        Assert.Equal("success", response.Value.GetProperty("status").GetString());
    }
}