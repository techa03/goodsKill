package com.goodskill.service.handler;

import com.goodskill.core.pojo.dto.SeckillWebMockRequestDTO;
import jakarta.annotation.Resource;
import lombok.Setter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@Setter
public class PreRequestPipeline {
    @Resource
    private List<AbstractPreRequestHandler> prePreRequestHandlers;

    public void handle(SeckillWebMockRequestDTO request) {
        prePreRequestHandlers.stream().sorted(Comparator.comparing(Ordered::getOrder))
                .forEach(it -> it.handle(request));
    }

}
