package com.goodskill.service.controller;

import com.goodskill.core.enums.CommonConstants;
import com.goodskill.core.exception.SeckillException;
import com.goodskill.core.info.Result;
import com.goodskill.core.pojo.dto.OrderDTO;
import com.goodskill.core.pojo.dto.SuccessKilledDTO;
import com.goodskill.core.pojo.vo.SeckillVO;
import com.goodskill.core.rest.client.OrderRestClient;
import com.goodskill.core.util.MD5Util;
import com.goodskill.service.inner.SeckillService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 顾客下单接口测试：md5 校验、库存不足/重复下单拒绝、正常下单与订单创建失败分支。
 */
@ExtendWith(MockitoExtension.class)
class SeckillCustomerControllerTest {

    @InjectMocks
    private SeckillCustomerController controller;

    @Mock
    private SeckillService seckillService;

    @Mock
    private OrderRestClient orderRestClient;

    private static final long SECKILL_ID = 1005L;
    private static final String PHONE = "18888888890";
    private String validMd5;

    @BeforeEach
    void setUp() {
        validMd5 = MD5Util.getMD5(SECKILL_ID);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CommonConstants.USER_ID_HEADER, "21");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldRejectInvalidMd5BeforeTouchingStock() {
        Result<Map<String, Object>> result = controller.executeSeckill(SECKILL_ID, PHONE, "bad-md5");

        assertEquals(Result.FAIL, result.getCode());
        assertEquals("秒杀地址已失效", result.getMsg());
        verifyNoInteractions(seckillService, orderRestClient);
    }

    @Test
    void shouldRejectWhenStockInsufficientOrDuplicateOrder() {
        when(seckillService.reduceNumber(any(SuccessKilledDTO.class))).thenReturn(0);

        Result<Map<String, Object>> result = controller.executeSeckill(SECKILL_ID, PHONE, validMd5);

        assertEquals(Result.FAIL, result.getCode());
        assertEquals("秒杀失败，库存不足", result.getMsg());
        verify(seckillService, never()).findById(any());
        verifyNoInteractions(orderRestClient);
    }

    @Test
    void shouldCreateOrderWhenSeckillSucceeds() {
        when(seckillService.reduceNumber(any(SuccessKilledDTO.class))).thenReturn(1);
        SeckillVO seckill = new SeckillVO();
        seckill.setSeckillId(SECKILL_ID);
        seckill.setName("小米max2");
        seckill.setPhotoUrl("http://img");
        seckill.setPrice(new BigDecimal("1499"));
        when(seckillService.findById(SECKILL_ID)).thenReturn(seckill);
        when(orderRestClient.saveRecord(any(OrderDTO.class))).thenReturn("ORDER-1");

        Result<Map<String, Object>> result = controller.executeSeckill(SECKILL_ID, PHONE, validMd5);

        assertEquals(Result.SUCCESS, result.getCode());
        assertEquals("ORDER-1", result.getData().get("orderId"));
        assertEquals(SECKILL_ID, result.getData().get("seckillId"));
        assertEquals(PHONE, result.getData().get("userPhone"));
        assertEquals(1, result.getData().get("state"));

        ArgumentCaptor<OrderDTO> captor = ArgumentCaptor.forClass(OrderDTO.class);
        verify(orderRestClient).saveRecord(captor.capture());
        OrderDTO saved = captor.getValue();
        assertEquals("21", saved.getUserId());
        assertEquals(PHONE, saved.getUserPhone());
        assertEquals("小米max2", saved.getGoodsName());
        assertEquals(1499.0D, saved.getSeckillPrice());
    }

    @Test
    void shouldFailWhenOrderCreationThrows() {
        when(seckillService.reduceNumber(any(SuccessKilledDTO.class))).thenReturn(1);
        SeckillVO seckill = new SeckillVO();
        seckill.setSeckillId(SECKILL_ID);
        seckill.setName("小米max2");
        seckill.setPrice(new BigDecimal("1499"));
        when(seckillService.findById(SECKILL_ID)).thenReturn(seckill);
        when(orderRestClient.saveRecord(any(OrderDTO.class))).thenThrow(new RuntimeException("mongo down"));

        SeckillException exception = assertThrows(SeckillException.class,
                () -> controller.executeSeckill(SECKILL_ID, PHONE, validMd5));

        assertTrue(exception.getMessage().contains("创建订单失败"));
    }

    @Test
    void shouldFailWhenSeckillNotFoundAfterReduce() {
        when(seckillService.reduceNumber(any(SuccessKilledDTO.class))).thenReturn(1);
        when(seckillService.findById(SECKILL_ID)).thenReturn(null);

        SeckillException exception = assertThrows(SeckillException.class,
                () -> controller.executeSeckill(SECKILL_ID, PHONE, validMd5));

        assertTrue(exception.getMessage().contains("商品信息不存在"));
        verifyNoInteractions(orderRestClient);
    }
}
