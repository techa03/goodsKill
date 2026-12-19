package com.goodskill.service.mock.strategy.impl;

import com.goodskill.core.enums.Events;
import com.goodskill.core.pojo.dto.SeckillMockRequestDTO;
import com.goodskill.service.entity.Seckill;
import com.goodskill.service.entity.SuccessKilled;
import com.goodskill.service.mapper.SeckillMapper;
import com.goodskill.service.mapper.SuccessKilledMapper;
import com.goodskill.service.mock.strategy.GoodsKillStrategy;
import com.goodskill.service.util.StateMachineService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 场景十一：本地原子扣减（ConcurrentHashMap + synchronized 锁单个秒杀活动）。
 * <p>
 * 注意：goodskill-canal 模块已停用，本策略不再依赖 Canal binlog 监听，
 * 秒杀结果通过本地数据库写入完成，仅保留该场景用于对比本地锁与数据库原子扣减。
 *
 * @author techa03
 * @date 2022/5/14
 */
@Component
@Slf4j
public class AtomicWithCanalStrategy implements GoodsKillStrategy {

    @Resource
    private SeckillMapper seckillMapper;
    @Resource
    private SuccessKilledMapper successKilledMapper;
    @Resource
    private StateMachineService stateMachineService;

    private final ConcurrentHashMap<Long, Object> seckillIdList = new ConcurrentHashMap<>();

    @Override
    public void execute(SeckillMockRequestDTO requestDto) {
        Long seckillId = requestDto.getSeckillId();
        String userId = requestDto.getPhoneNumber();
        // 此处已优化，锁单个商品而不是整个方法
        Object seckillMonitor = seckillIdList.get(seckillId);
        if (seckillMonitor == null) {
            Object value = new Object();
            seckillIdList.put(seckillId, value);
        }
        synchronized (seckillIdList.get(seckillId)) {
            Seckill seckill = seckillMapper.selectById(seckillId);
            if (seckill.getNumber() > 0) {
                seckillMapper.reduceNumber(seckillId, new Date());
                SuccessKilled record = new SuccessKilled();
                record.setSeckillId(seckillId);
                record.setUserPhone(String.valueOf(userId));
                record.setStatus(1);
                record.setCreateTime(new Date());
                successKilledMapper.insert(record);
            } else {
                stateMachineService.feedMachine(Events.ACTIVITY_CALCULATE, seckillId);
                if (log.isDebugEnabled()) {
                    log.debug("#execute 库存不足，无法继续秒杀！");
                }
            }
        }
    }
}
