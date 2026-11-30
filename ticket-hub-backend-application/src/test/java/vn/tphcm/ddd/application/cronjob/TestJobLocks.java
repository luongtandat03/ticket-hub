package vn.tphcm.ddd.application.cronjob;

import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedLocker;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * JobLock giả cho test các job @Scheduled, không cần Redis.
 */
public final class TestJobLocks {

    private TestJobLocks() {
    }

    /** Luôn giành được khóa: test chỉ tập trung vào việc job làm. */
    public static JobLock alwaysAcquired() {
        return withTryLockResult(true);
    }

    /** Instance khác đang giữ khóa: job phải bỏ qua vòng này. */
    public static JobLock heldByAnotherInstance() {
        return withTryLockResult(false);
    }

    private static JobLock withTryLockResult(boolean acquired) {
        RedisDistributedService service = mock(RedisDistributedService.class);
        RedisDistributedLocker locker = mock(RedisDistributedLocker.class);
        when(service.getRedisDistributedLock(anyString())).thenReturn(locker);
        try {
            when(locker.tryLock(anyLong(), anyLong(), any())).thenReturn(acquired);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        return new JobLock(service);
    }
}
