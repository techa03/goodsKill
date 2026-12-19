package com.goodskill.service.impl;

import com.goodskill.core.exception.SeckillCloseException;
import com.goodskill.core.pojo.dto.SuccessKilledDTO;
import com.goodskill.service.entity.SuccessKilled;
import com.goodskill.service.impl.dubbo.SeckillServiceImpl;
import com.goodskill.service.inner.SeckillService;
import com.goodskill.service.mapper.SeckillMapper;
import com.goodskill.service.mapper.SuccessKilledMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 下单扣库存测试：重复下单（唯一键冲突）与库存不足分支返回 0/抛出关闭异常，不产生成功记录。
 */
@ExtendWith(MockitoExtension.class)
class SeckillOrderServiceTest {

    @InjectMocks
    private SeckillServiceImpl seckillService;

    @Mock
    private SeckillMapper baseMapper;

    @Mock
    private SuccessKilledMapper successKilledMapper;

    @Mock
    private SeckillService seckillServiceSelf;

    private SuccessKilledDTO request;

    @BeforeEach
    void setUp() {
        request = new SuccessKilledDTO();
        request.setSeckillId(1005L);
        request.setUserPhone("18888888890");
        request.setCreateTime(new java.util.Date());
    }

    @Test
    void reduceNumberShouldReturnZeroWhenDuplicateOrderInsertFails() {
        when(seckillServiceSelf.reduceNumberInner(any(SuccessKilledDTO.class)))
                .thenThrow(new DuplicateKeyException("duplicate success_killed"));

        int result = seckillService.reduceNumber(request);

        assertEquals(0, result, "重复下单应被拒绝并返回 0");
    }

    @Test
    void reduceNumberShouldReturnOneWhenInnerSucceeds() {
        when(seckillServiceSelf.reduceNumberInner(request)).thenReturn(1);

        int result = seckillService.reduceNumber(request);

        assertEquals(1, result);
    }

    @Test
    void reduceNumberInnerShouldThrowCloseExceptionWhenStockInsufficient() {
        when(successKilledMapper.insert(any(SuccessKilled.class))).thenReturn(1);
        when(baseMapper.update(isNull(), any())).thenReturn(0);

        assertThrows(SeckillCloseException.class, () -> seckillService.reduceNumberInner(request));

        verify(successKilledMapper).insert(any(SuccessKilled.class));
    }

    @Test
    void reduceNumberInnerShouldInsertAndDecreaseStockWhenSuccess() {
        when(successKilledMapper.insert(any(SuccessKilled.class))).thenReturn(1);
        when(baseMapper.update(isNull(), any())).thenReturn(1);

        int result = seckillService.reduceNumberInner(request);

        assertEquals(1, result);
        verify(successKilledMapper).insert(any(SuccessKilled.class));
        verify(baseMapper).update(isNull(), any());
    }

    @Test
    void reduceNumberInnerShouldNotUpdateStockWhenInsertDuplicate() {
        when(successKilledMapper.insert(any(SuccessKilled.class)))
                .thenThrow(new DuplicateKeyException("duplicate"));

        assertThrows(DuplicateKeyException.class, () -> seckillService.reduceNumberInner(request));

        verify(baseMapper, never()).update(isNull(), any());
    }
}
