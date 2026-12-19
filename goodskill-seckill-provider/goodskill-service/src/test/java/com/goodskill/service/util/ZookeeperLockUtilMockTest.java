package com.goodskill.service.util;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ZookeeperLockUtilMockTest {
    @InjectMocks
    private ZookeeperLockUtil zookeeperLockUtil;
    @Mock
    private CuratorFramework client;

    @Test
    public void lock() {
        assertNull(zookeeperLockUtil.lock(1L));
    }

    @Test
    public void shouldReturnNullWhenLockNotAcquired() {
        try (MockedConstruction<InterProcessMutex> mocked = mockConstruction(InterProcessMutex.class,
                (mock, context) -> when(mock.acquire(1000L, TimeUnit.MILLISECONDS)).thenReturn(false))) {
            assertNull(zookeeperLockUtil.lock(1L));
        }
    }

    @Test
    public void shouldReturnMutexWhenLockAcquired() {
        try (MockedConstruction<InterProcessMutex> mocked = mockConstruction(InterProcessMutex.class,
                (mock, context) -> when(mock.acquire(1000L, TimeUnit.MILLISECONDS)).thenReturn(true))) {
            InterProcessMutex lock = zookeeperLockUtil.lock(1L);

            assertNotNull(lock);
            assertSame(mocked.constructed().get(0), lock);
        }
    }

    @Test
    public void shouldReturnNullWhenAcquireThrows() {
        try (MockedConstruction<InterProcessMutex> mocked = mockConstruction(InterProcessMutex.class,
                (mock, context) -> when(mock.acquire(1000L, TimeUnit.MILLISECONDS))
                        .thenThrow(new InterruptedException("acquire interrupted")))) {
            assertNull(zookeeperLockUtil.lock(2L));
        }
    }

}
