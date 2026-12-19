package com.goodskill.service.mock.strategy;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.flow.FlowException;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.goodskill.core.pojo.dto.SeckillMockRequestDTO;
import com.goodskill.service.inner.SeckillExecutor;
import com.goodskill.service.mock.strategy.impl.SentinelLimitStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static com.goodskill.core.enums.SeckillSolutionEnum.SENTINEL_LIMIT;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * SentinelLimitStrategy 单元测试
 * 测试基于Sentinel限流的秒杀策略
 */
@ExtendWith(MockitoExtension.class)
class SentinelLimitStrategyTest {

    @InjectMocks
    private SentinelLimitStrategy sentinelLimitStrategy;

    @Mock
    private SeckillExecutor seckillExecutor;

    /**
     * 测试：正常执行秒杀（未触发限流）
     */
    @Test
    void shouldExecuteSeckillWhenNotLimited() {
        // Given
        long seckillId = 1L;
        String phoneNumber = "13800138000";
        String taskId = "task-001";
        SeckillMockRequestDTO requestDto = new SeckillMockRequestDTO();
        requestDto.setSeckillId(seckillId);
        requestDto.setPhoneNumber(phoneNumber);
        requestDto.setTaskId(taskId);

        // When
        sentinelLimitStrategy.execute(requestDto);

        // Then
        verify(seckillExecutor).dealSeckill(seckillId, phoneNumber, SENTINEL_LIMIT.getName(), taskId);
    }

    /**
     * 测试：参数正确传递
     */
    @Test
    void shouldPassCorrectParametersToExecutor() {
        // Given
        long seckillId = 2L;
        String phoneNumber = "13900139000";
        String taskId = "task-002";
        SeckillMockRequestDTO requestDto = new SeckillMockRequestDTO();
        requestDto.setSeckillId(seckillId);
        requestDto.setPhoneNumber(phoneNumber);
        requestDto.setTaskId(taskId);

        // When
        sentinelLimitStrategy.execute(requestDto);

        // Then
        verify(seckillExecutor, times(1)).dealSeckill(
                eq(seckillId),
                eq(phoneNumber),
                eq(SENTINEL_LIMIT.getName()),
                eq(taskId)
        );
    }

    @AfterEach
    void clearFlowRules() {
        FlowRuleManager.loadRules(new ArrayList<>());
    }

    /**
     * 测试：限流 blockHandler 与 execute(SeckillMockRequestDTO) 参数匹配，可正常被 Sentinel 调用
     */
    @Test
    void shouldHandleBlockException() {
        SeckillMockRequestDTO requestDto = new SeckillMockRequestDTO();
        requestDto.setSeckillId(4L);
        requestDto.setPhoneNumber("13800138003");
        requestDto.setTaskId("task-004");

        assertDoesNotThrow(() -> sentinelLimitStrategy.exceptionHandler(requestDto, new FlowException("limit")));
    }

    /**
     * 测试：没有配置限流规则时加载本地默认规则，避免场景十退化成场景五
     */
    @Test
    void shouldLoadDefaultFlowRuleWhenNoRuleConfigured() {
        FlowRuleManager.loadRules(new ArrayList<>());
        ReflectionTestUtils.setField(sentinelLimitStrategy, "defaultQps", 100.0D);

        sentinelLimitStrategy.initDefaultFlowRule();

        List<FlowRule> rules = FlowRuleManager.getRules();
        assertTrue(rules.stream().anyMatch(rule -> "limit".equals(rule.getResource())));
    }

    /**
     * 测试：SentinelResource 注解的资源名与 blockHandler 签名必须和 execute(SeckillMockRequestDTO) 匹配
     */
    @Test
    void shouldDeclareMatchingBlockHandlerSignatureAndResourceName() throws Exception {
        Method execute = SentinelLimitStrategy.class.getMethod("execute", SeckillMockRequestDTO.class);
        SentinelResource resource = execute.getAnnotation(SentinelResource.class);

        assertNotNull(resource);
        assertEquals("limit", resource.value());
        assertEquals("exceptionHandler", resource.blockHandler());

        Method handler = SentinelLimitStrategy.class.getMethod(
                "exceptionHandler", SeckillMockRequestDTO.class, BlockException.class);
        assertTrue(Modifier.isPublic(handler.getModifiers()));
        assertEquals(void.class, handler.getReturnType());
    }

    /**
     * 测试：已存在规则时不能用本地默认规则覆盖
     */
    @Test
    void shouldKeepExistingRuleWhenDefaultRuleInitialized() {
        FlowRule existing = new FlowRule("limit");
        existing.setGrade(com.alibaba.csp.sentinel.slots.block.RuleConstant.FLOW_GRADE_QPS);
        existing.setCount(5.0D);
        List<FlowRule> existingRules = new ArrayList<>();
        existingRules.add(existing);
        FlowRuleManager.loadRules(existingRules);
        ReflectionTestUtils.setField(sentinelLimitStrategy, "defaultQps", 100.0D);

        sentinelLimitStrategy.initDefaultFlowRule();

        List<FlowRule> rules = FlowRuleManager.getRules();
        assertEquals(1, rules.size());
        assertEquals(5.0D, rules.get(0).getCount());
    }

    /**
     * 测试：执行器异常时正常抛出
     * 注意：实际限流行为由Sentinel框架控制，单元测试中不模拟限流场景
     */
    @Test
    void shouldPropagateExceptionWhenExecutorFails() {
        // Given
        long seckillId = 3L;
        SeckillMockRequestDTO requestDto = new SeckillMockRequestDTO();
        requestDto.setSeckillId(seckillId);
        requestDto.setPhoneNumber("13800138002");
        requestDto.setTaskId("task-003");

        doThrow(new RuntimeException("秒杀执行失败"))
                .when(seckillExecutor).dealSeckill(anyLong(), anyString(), anyString(), anyString());

        // When & Then
        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
            sentinelLimitStrategy.execute(requestDto);
        });

        verify(seckillExecutor).dealSeckill(seckillId, "13800138002", SENTINEL_LIMIT.getName(), "task-003");
    }
}
