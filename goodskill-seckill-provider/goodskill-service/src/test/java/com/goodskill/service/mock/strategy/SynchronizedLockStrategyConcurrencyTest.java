package com.goodskill.service.mock.strategy;

import com.goodskill.core.enums.States;
import com.goodskill.core.pojo.dto.SeckillMockRequestDTO;
import com.goodskill.service.entity.Seckill;
import com.goodskill.service.entity.SuccessKilled;
import com.goodskill.service.mapper.SeckillMapper;
import com.goodskill.service.mapper.SuccessKilledMapper;
import com.goodskill.service.mock.strategy.impl.SynchronizedLockStrategy;
import com.goodskill.service.util.StateMachineService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.stream.function.StreamBridge;

import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 同步锁策略并发回归测试：库存 5、并发请求 10 时只能成功 5 笔，不能超卖。
 */
@ExtendWith(MockitoExtension.class)
class SynchronizedLockStrategyConcurrencyTest {

    @InjectMocks
    private SynchronizedLockStrategy strategy;

    @Mock
    private SeckillMapper seckillMapper;

    @Mock
    private SuccessKilledMapper successKilledMapper;

    @Mock
    private StreamBridge streamBridge;

    @Mock
    private StateMachineService stateMachineService;

    @Test
    void shouldSellExactlyFiveWhenTenRequestsConcurrentlyForStockFive() throws Exception {
        long seckillId = 1000L;
        int stock = 5;
        int requests = 10;
        AtomicInteger stockCounter = new AtomicInteger(stock);
        AtomicInteger successCounter = new AtomicInteger();

        when(seckillMapper.selectById(seckillId)).thenAnswer(invocation -> {
            Seckill seckill = new Seckill();
            seckill.setSeckillId(seckillId);
            seckill.setNumber(stockCounter.get());
            return seckill;
        });
        when(seckillMapper.reduceNumber(eq(seckillId), any(Date.class))).thenAnswer(invocation -> {
            stockCounter.decrementAndGet();
            return 1;
        });
        when(successKilledMapper.insert(any(SuccessKilled.class))).thenAnswer(invocation -> {
            successCounter.incrementAndGet();
            return 1;
        });
        when(stateMachineService.checkState(seckillId, States.IN_PROGRESS)).thenReturn(false);

        ExecutorService executor = Executors.newFixedThreadPool(requests);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(requests);
        for (int i = 0; i < requests; i++) {
            final String phone = "1380000" + i;
            executor.submit(() -> {
                try {
                    startGate.await();
                    strategy.execute(new SeckillMockRequestDTO(seckillId, 1, phone, "task-1"));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        startGate.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS), "并发秒杀任务应在 10 秒内完成");
        executor.shutdownNow();

        assertEquals(stock, successCounter.get(), "库存 5 时只能成功 5 笔");
        assertEquals(0, stockCounter.get(), "库存最终应为 0");
        verify(seckillMapper, times(stock)).reduceNumber(eq(seckillId), any(Date.class));
        verify(successKilledMapper, times(stock)).insert(any(SuccessKilled.class));
    }
}
