package com.goodskill.service.config;

import com.goodskill.core.enums.Events;
import com.goodskill.core.enums.States;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.statemachine.config.StateMachineFactory;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 真实状态机配置测试：验证进行中/计算中状态可以重置回 INIT 并重新开始（演示可复跑）。
 */
class StateMachineConfigTest {

    @Test
    @SuppressWarnings("unchecked")
    void shouldResetFromInProgressAndCalculatingThenAllowRerun() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(StateMachineConfig.class)) {
            StateMachineFactory<States, Events> factory =
                    (StateMachineFactory<States, Events>) context.getBean(StateMachineFactory.class);
            StateMachine<States, Events> machine = factory.getStateMachine("seckill-1000");
            machine.startReactively().block();

            assertEquals(States.INIT, machine.getState().getId());

            assertTrue(send(machine, Events.ACTIVITY_START));
            assertEquals(States.IN_PROGRESS, machine.getState().getId());

            // 活动进行中也能重置，保证演示可复跑
            assertTrue(send(machine, Events.ACTIVITY_RESET));
            assertEquals(States.INIT, machine.getState().getId());

            assertTrue(send(machine, Events.ACTIVITY_START));
            assertEquals(States.IN_PROGRESS, machine.getState().getId());

            assertTrue(send(machine, Events.ACTIVITY_CALCULATE));
            assertEquals(States.CALCULATING, machine.getState().getId());

            assertTrue(send(machine, Events.ACTIVITY_RESET));
            assertEquals(States.INIT, machine.getState().getId());
        }
    }

    private boolean send(StateMachine<States, Events> machine, Events event) {
        StateMachineEventResult<States, Events> result =
                machine.sendEvent(Mono.just(MessageBuilder.withPayload(event).build())).blockLast();
        assertNotNull(result);
        return StateMachineEventResult.ResultType.ACCEPTED.equals(result.getResultType());
    }
}
