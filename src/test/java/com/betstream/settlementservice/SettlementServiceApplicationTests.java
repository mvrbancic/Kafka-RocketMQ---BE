package com.betstream.settlementservice;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
    "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.autoconfigure.exclude=org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration",
    "DB_URL=jdbc:h2:mem:betdb;DB_CLOSE_DELAY=-1",
    "DB_USERNAME=sa",
    "DB_PASSWORD=password",
    "DB_DRIVER=org.h2.Driver",
    "DB_PLATFORM=org.hibernate.dialect.H2Dialect",
    "KAFKA_TOPIC_EVENT_OUTCOMES=event-outcomes",
    "KAFKA_CONSUMER_GROUP_ID=bet-settlement-group",
    "ROCKETMQ_TOPIC_BET_SETTLEMENTS=bet-settlements",
    "ROCKETMQ_CONSUMER_GROUP=bet-settlement-consumer-group",
    "ROCKETMQ_PRODUCER_GROUP=bet-settlement-producer-group",
    "ROCKETMQ_NAME_SERVER=localhost:9876"
})
@EmbeddedKafka(partitions = 1, topics = {"event-outcomes"})
class SettlementServiceApplicationTests {

    @MockitoBean
    private RocketMQTemplate rocketMQTemplate;

    @Test
    void contextLoads() {
    }
}
