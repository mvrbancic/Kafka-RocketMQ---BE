package com.betstream.settlementservice.kafka;

import com.betstream.settlementservice.dto.EventOutcomeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeProducer {

    private final KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;

    @Value("${app.kafka.topic.event-outcomes}")
    private String topic;

    public void publish(EventOutcomeMessage message) {
        kafkaTemplate.send(topic, message.getEventId().toString(), message);
        log.info("Published event outcome for eventId={}", message.getEventId());
    }
}
