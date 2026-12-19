package com.goodskill.service.handler;

import com.goodskill.core.enums.Events;
import com.goodskill.core.pojo.dto.SeckillWebMockRequestDTO;
import com.goodskill.core.rest.client.OrderRestClient;
import com.goodskill.service.common.RedisService;
import com.goodskill.service.entity.Seckill;
import com.goodskill.service.mapper.SeckillMapper;
import com.goodskill.service.mapper.SuccessKilledMapper;
import com.goodskill.service.util.StateMachineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 状态机 prepare 链路测试：校验失败时不能继续重置 DB/Redis/Mongo，成功时状态机校验必须先于 DB 重置。
 */
@ExtendWith(MockitoExtension.class)
class StateMachinePrepareOrderTest {

    @Mock
    private StateMachineService stateMachineService;
    @Mock
    private SeckillMapper seckillMapper;
    @Mock
    private SuccessKilledMapper successKilledMapper;
    @Mock
    private RedisService redisService;
    @Mock
    private OrderRestClient orderRestClient;

    private PreRequestPipeline pipeline;
    private SeckillWebMockRequestDTO request;

    @BeforeEach
    void setUp() {
        StateMachinePreRequestHandler stateMachineHandler = new StateMachinePreRequestHandler();
        ReflectionTestUtils.setField(stateMachineHandler, "stateMachineService", stateMachineService);

        DatabasePreRequestHandler databaseHandler = new DatabasePreRequestHandler();
        ReflectionTestUtils.setField(databaseHandler, "seckillMapper", seckillMapper);
        ReflectionTestUtils.setField(databaseHandler, "successKilledMapper", successKilledMapper);

        RedisPreRequestHandler redisHandler = new RedisPreRequestHandler();
        ReflectionTestUtils.setField(redisHandler, "redisService", redisService);

        MongoPreRequestHandler mongoHandler = new MongoPreRequestHandler();
        ReflectionTestUtils.setField(mongoHandler, "orderRestClient", orderRestClient);

        pipeline = new PreRequestPipeline();
        // 故意乱序传入，验证 pipeline 会按 order 排序，状态机 handler 必须最先执行
        pipeline.setPrePreRequestHandlers(List.of(mongoHandler, redisHandler, databaseHandler, stateMachineHandler));

        request = new SeckillWebMockRequestDTO();
        request.setSeckillId(1000L);
        request.setSeckillCount(10);
        request.setTaskId("task-1");
    }

    @Test
    void shouldNotResetDatabaseOrCacheWhenStateMachineResetRejected() {
        when(stateMachineService.feedMachine(Events.ACTIVITY_RESET, 1000L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> pipeline.handle(request));

        verify(stateMachineService).initStateMachine(1000L);
        verify(stateMachineService).feedMachine(Events.ACTIVITY_RESET, 1000L);
        verifyNoInteractions(seckillMapper, successKilledMapper, redisService, orderRestClient);
    }

    @Test
    void shouldRunStateMachineValidationBeforeDatabaseReset() {
        when(stateMachineService.feedMachine(Events.ACTIVITY_RESET, 1000L)).thenReturn(true);
        when(stateMachineService.feedMachine(Events.ACTIVITY_START, 1000L)).thenReturn(true);
        Seckill cached = new Seckill();
        cached.setSeckillId(1000L);
        when(redisService.getSeckill(1000L)).thenReturn(cached);

        pipeline.handle(request);

        InOrder order = inOrder(stateMachineService, seckillMapper, successKilledMapper, redisService, orderRestClient);
        order.verify(stateMachineService).initStateMachine(1000L);
        order.verify(stateMachineService).feedMachine(Events.ACTIVITY_RESET, 1000L);
        order.verify(stateMachineService).feedMachine(Events.ACTIVITY_START, 1000L);
        order.verify(seckillMapper).updateById(any(Seckill.class));
        order.verify(successKilledMapper).delete(any());
        order.verify(redisService).removeSeckill(1000L);
        order.verify(orderRestClient).deleteRecord(1000L);
    }
}
