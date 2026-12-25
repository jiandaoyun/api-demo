package util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LimitUtil {
    public static final int DEFAULT_BUCKET_MS = 1000;
    public static final int DEFAULT_LIMIT = 50;

    private static volatile int seq = 0;

    private static final int bucket = DEFAULT_BUCKET_MS;

    private static volatile List<Long> requestTimeList = new ArrayList<>(Collections.nCopies(DEFAULT_LIMIT, 0L));

    private LimitUtil() {
    }

    public static int getBucket() {
        return bucket;
    }

    public static int getLimit() {
        return requestTimeList.size();
    }

    /**
     * 限流实现 用 static synchronized 修饰 表示 对类上锁
     *
     * @throws InterruptedException
     */
    public static synchronized void tryBeforeRun() throws InterruptedException {
        long now = System.currentTimeMillis();
        // 当前时间 与 前limit个请求的时间 作比较
        long interval = now - requestTimeList.get(seq);
        if (interval < 0) {
            // 执行时间: t[seq]+bucket=now-interval+bucket
            // 等待时间: bucket-interval
            Thread.sleep(bucket - interval);
            // 重新等待
            tryBeforeRun();
            return;
        }
        if (interval < bucket) {
            requestTimeList.set(seq, requestTimeList.get(seq) + bucket);
            Thread.sleep(bucket - interval);
        } else {
            requestTimeList.set(seq, now);
        }
        seq = (seq + 1) % requestTimeList.size();
    }
}
