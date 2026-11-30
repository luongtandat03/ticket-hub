package vn.tphcm.ddd.application.cronjob;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedLocker;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedService;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class JobLockTest {

    private static final String JOB = "OUTBOX:ORDER:";

    private final RedisDistributedService service = mock(RedisDistributedService.class);
    private final RedisDistributedLocker locker = mock(RedisDistributedLocker.class);
    private final JobLock jobLock = new JobLock(service);

    @BeforeEach
    void setUp() {
        when(service.getRedisDistributedLock("LOCK:JOB:" + JOB)).thenReturn(locker);
    }

    @Test
    void tryLock_doesNotWaitAndUsesWatchdogLease() throws Exception {
        when(locker.tryLock(0, -1, TimeUnit.SECONDS)).thenReturn(true);

        jobLock.runExclusively(JOB, () -> {
        });

        // Chờ 0 giây: instance khác đang chạy thì bỏ vòng này. Lease -1: watchdog tự gia hạn khi job chạy lâu
        verify(locker).tryLock(0, -1, TimeUnit.SECONDS);
    }

    @Test
    void lockAcquired_runsTaskThenReleasesLock() throws Exception {
        when(locker.tryLock(0, -1, TimeUnit.SECONDS)).thenReturn(true);
        Runnable task = mock(Runnable.class);

        jobLock.runExclusively(JOB, task);

        InOrder order = inOrder(task, locker);
        order.verify(task).run();
        order.verify(locker).unlock();
    }

    @Test
    void lockHeldByAnotherInstance_taskIsSkipped() throws Exception {
        when(locker.tryLock(0, -1, TimeUnit.SECONDS)).thenReturn(false);
        Runnable task = mock(Runnable.class);

        jobLock.runExclusively(JOB, task);

        verify(task, never()).run();
    }

    @Test
    void taskFails_lockIsStillReleasedAndErrorPropagates() throws Exception {
        when(locker.tryLock(0, -1, TimeUnit.SECONDS)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> jobLock.runExclusively(JOB, () -> {
            throw new IllegalStateException("boom");
        }));

        verify(locker).unlock();
    }

    @Test
    void redisDown_taskDoesNotRunAndErrorPropagates() throws Exception {
        // Mất kết nối Redis thì Redisson ném exception chứ không trả false
        when(locker.tryLock(0, -1, TimeUnit.SECONDS)).thenThrow(new IllegalStateException("redis down"));
        Runnable task = mock(Runnable.class);

        assertThrows(IllegalStateException.class, () -> jobLock.runExclusively(JOB, task));

        verify(task, never()).run();
    }

    @Test
    void interrupted_taskDoesNotRunAndInterruptFlagIsRestored() throws Exception {
        when(locker.tryLock(0, -1, TimeUnit.SECONDS)).thenThrow(new InterruptedException());
        Runnable task = mock(Runnable.class);

        jobLock.runExclusively(JOB, task);

        verify(task, never()).run();
        // Thread.interrupted() đọc rồi xoá cờ, để không ảnh hưởng test khác chạy cùng luồng
        assertTrue(Thread.interrupted());
    }
}
