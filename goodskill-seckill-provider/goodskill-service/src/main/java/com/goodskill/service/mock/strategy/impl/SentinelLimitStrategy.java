package com.goodskill.service.mock.strategy.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.goodskill.core.pojo.dto.SeckillMockRequestDTO;
import com.goodskill.service.inner.SeckillExecutor;
import com.goodskill.service.mock.strategy.GoodsKillStrategy;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.goodskill.core.enums.SeckillSolutionEnum.SENTINEL_LIMIT;

/**
 * Sentinel限流+数据库原子性更新
 *
 * @author techa03
 * @date 2021/2/6
 */
@Component
@Slf4j
public class SentinelLimitStrategy implements GoodsKillStrategy {

    private static final String RESOURCE_NAME = "limit";

    @Autowired
    private SeckillExecutor seckillExecutor;

    /**
     * 未从 Nacos/Sentinel 控制台加载到规则时使用的本地兜底 QPS。
     * 不配置时场景十会退化成场景五（纯数据库原子扣减），这里补一个默认规则保证限流演示可见。
     */
    @Value("${seckill.sentinel.default-qps:100}")
    private double defaultQps;

    @Override
    @SentinelResource(value = RESOURCE_NAME, blockHandler = "exceptionHandler")
    public void execute(SeckillMockRequestDTO requestDto) {
        seckillExecutor.dealSeckill(requestDto.getSeckillId(), requestDto.getPhoneNumber(), SENTINEL_LIMIT.getName(), requestDto.getTaskId());
    }

    /**
     * Block 异常处理函数：参数最后多一个 BlockException，其余与原函数 execute(SeckillMockRequestDTO) 一致。
     */
    public void exceptionHandler(SeckillMockRequestDTO requestDto, BlockException ex) {
        log.warn("Sentinel限流已拦截秒杀请求, seckillId:{}, userPhone:{}, taskId:{}, blockType:{}",
                requestDto.getSeckillId(), requestDto.getPhoneNumber(), requestDto.getTaskId(), ex.getClass().getSimpleName());
    }

    @PostConstruct
    public void initDefaultFlowRule() {
        if (hasFlowRule()) {
            return;
        }
        FlowRule rule = new FlowRule(RESOURCE_NAME);
        rule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rule.setCount(defaultQps);
        List<FlowRule> rules = new ArrayList<>();
        rules.add(rule);
        FlowRuleManager.loadRules(rules);
        log.warn("未配置资源[{}]的Sentinel限流规则，已启用本地默认QPS={}，可通过Nacos或控制台覆盖", RESOURCE_NAME, defaultQps);
    }

    private boolean hasFlowRule() {
        List<FlowRule> rules = FlowRuleManager.getRules();
        return rules != null && rules.stream().anyMatch(rule -> RESOURCE_NAME.equals(rule.getResource()));
    }
}
