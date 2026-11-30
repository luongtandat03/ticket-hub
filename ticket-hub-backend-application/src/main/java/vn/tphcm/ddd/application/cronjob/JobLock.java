/*
 * @ (#) JobLock.java       1.0     10/25/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.cronjob;
/*
 * @author: Luong Tan Dat
 * @date: 10/25/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedLocker;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedService;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class JobLock {
    private final RedisDistributedService redisDistributedService;

    public void runExclusively(String jobName, Runnable task) {
        RedisDistributedLocker locker = redisDistributedService.getRedisDistributedLock("LOCK:JOB:" + jobName);
        boolean acquired = false;
        try {
            acquired = locker.tryLock(0, -1, TimeUnit.SECONDS);
            if (!acquired){
                return;
            }

            task.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (acquired){
                locker.unlock();
            }
        }
    }
}
