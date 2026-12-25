/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/05/31
*/
using Src.Base;

namespace Test;

[Collection("Limiter")]
[Trait("Category", "Unit")]
public class LimiterTest
{
    [Fact]
    public void TestTryBeforeRunMaxSpeed()
    {
        var limiter = new Limiter(200, 3);
        long start = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds();
        for (int i = 0; i < 4; i++)
        {
            limiter.TryBeforeRun();
        }
        long cost = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds() - start;
        Assert.True(cost >= 150, $"Expected limiter to throttle 4th call (~200ms), actual {cost}ms");
    }

    [Fact]
    public void TestGlobalDefaultLimiterAllows50RequestsWithinWindow()
    {
        long start = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds();
        List<ManualResetEvent> manualEvents = new List<ManualResetEvent>();
        for (int i = 0; i < 15; i++)
        {
            ManualResetEvent mre = new ManualResetEvent(false);
            manualEvents.Add(mre);
            ThreadPool.QueueUserWorkItem(Global.TryBeforeRun, mre);
        }
        WaitHandle.WaitAll(manualEvents.ToArray());
        long cost = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds() - start;
        Console.WriteLine(cost);
        // 限流上限为 50/s 时，15 次请求不应被卡满 2 秒
        Assert.True(cost < 1000, $"Expected 15 calls under 50/s limit to finish quickly, actual {cost}ms");
    }
}