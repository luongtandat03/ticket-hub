package vn.tphcm.ddd.infrastructure.distributed;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedLocker;
import vn.tphcm.ddd.infrastructure.distributed.redisson.impl.RedisDistributedLockerImpl;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class RedisDistributedLockerImplTest {

    private final RedissonClient redisson = mock(RedissonClient.class);
    private final RLock rLock = mock(RLock.class);
    private RedisDistributedLocker locker;

    @BeforeEach
    void setUp() {
        when(redisson.getLock("LOCK:JOB:X")).thenReturn(rLock);
        locker = new RedisDistributedLockerImpl(redisson).getRedisDistributedLock("LOCK:JOB:X");
    }

    @Test
    void tryLock_passesWaitAndLeaseToRedisson() throws Exception {
        when(rLock.tryLock(0, -1, TimeUnit.SECONDS)).thenReturn(true);

        assertTrue(locker.tryLock(0, -1, TimeUnit.SECONDS));
    }

    @Test
    void tryLock_lockHeldElsewhere_returnsFalse() throws Exception {
        when(rLock.tryLock(1, 5, TimeUnit.SECONDS)).thenReturn(false);

        assertFalse(locker.tryLock(1, 5, TimeUnit.SECONDS));
    }

    @Test
    void lock_passesLeaseToRedisson() {
        locker.lock(5, TimeUnit.SECONDS);

        verify(rLock).lock(5, TimeUnit.SECONDS);
    }

    @Test
    void unlock_heldByCurrentThread_releases() {
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(true);

        locker.unlock();

        verify(rLock).unlock();
    }

    @Test
    void unlock_heldByAnotherThreadOrInstance_keepsTheirLock() {
        // RLock.unlock() trên khóa của người khác ném IllegalMonitorStateException,
        // và nếu mở được thì instance kia mất khóa giữa chừng
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(false);

        locker.unlock();

        verify(rLock, never()).unlock();
    }

    @Test
    void unlock_alreadyExpired_doesNothing() {
        // Lease hết hạn trước khi việc làm xong: không còn gì để mở
        when(rLock.isLocked()).thenReturn(false);

        locker.unlock();

        verify(rLock, never()).unlock();
    }
}
