package com.betstream.settlementservice.rocketmq;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BetSettlementProducer {

    private final RocketMQTemplate rocketMQTemplate;

    @Value("${ROCKETMQ_TOPIC_BET_SETTLEMENTS}")
    private String topic;

    public void publish(BetSettlementMessage message) {
        rocketMQTemplate.convertAndSend(topic, message);
        log.info("Published settlement for betId={}", message.getBetId());
    }
}
