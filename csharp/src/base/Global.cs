/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/05/31
*/
namespace Src.Base;

public static class Global
{
    public static readonly string ApiKey = "TDlysl39yzl65V0ZmVf6AcSJTL3VwGYp";
    public static readonly string Host = "https://api.jiandaoyun.com/api";
    // 测试专用应用与表单 ID（默认留空，相关联调用例会自动跳过，避免误操作生产表单）
    public static readonly string AppId = "";
    public static readonly string EntryId = "";
    public static readonly string WorkflowEntryId = "";
    public static readonly Limiter DefaultLimiter = new Limiter(1000, 50);

    public static void TryBeforeRun(object? obj)
    {
        if (obj == null)
        {
            throw new Exception("unknown error");
        }
        ManualResetEvent mre = (ManualResetEvent)obj;
        DefaultLimiter.TryBeforeRun();
        mre.Set();
    }

    public static readonly HttpClient DefaultHttpClient = new HttpClient();
    public static readonly HttpClient UploadHttpClient = new HttpClient();

    static Global()
    {
        DefaultHttpClient.Timeout = TimeSpan.FromSeconds(5);
        UploadHttpClient.Timeout = Timeout.InfiniteTimeSpan;
    }
}