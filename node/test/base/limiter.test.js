/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/05/18
 */

import { defaultLimiter, sleep } from '../../src/base/limiter';

export const limiterTest = 'limiterTest';

describe('limiter test', () => {
    test('max speed', async () => {
        let count = 0;
        for (let i = 0; i < 60; i++) {
            defaultLimiter.tryBeforeRun().then(() => {
                console.log(new Date());
                count++;
            });
        }
        await sleep(1200); // 60个满速情况需要约1s（50次/秒）
        console.log('total run:', count);
        expect(count).toEqual(60);
    });

    test('slow speed', async () => {
        for (let i = 0; i < 3; i++) {
            await sleep(1000);
            defaultLimiter.tryBeforeRun().then(() => {
                console.log(new Date());
            });
        }
    });
});
