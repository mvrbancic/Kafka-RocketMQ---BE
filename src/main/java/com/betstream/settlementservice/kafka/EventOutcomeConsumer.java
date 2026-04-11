package com.betstream.settlementservice.kafka;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import com.betstream.settlementservice.dto.EventOutcomeMessage;
import com.betstream.settlementservice.rocketmq.BetSettlementProducer;
import com.betstream.settlementservice.service.BetMatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeConsumer {

    private final BetMatchingService betMatchingService;
    private final BetSettlementProducer betSettlementProducer;

    @KafkaListener(topics = "${app.kafka.topic.event-outcomes}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(EventOutcomeMessage message) {
        log.info("Received event outcome for eventId={}", message.getEventId());
        List<BetSettlementMessage> settlements =
            betMatchingService.findPendingBets(message.getEventId(), message.getEventWinnerId());
        log.info("Found {} pending bets for eventId={}", settlements.size(), message.getEventId());
        settlements.forEach(betSettlementProducer::publish);
    }
}
