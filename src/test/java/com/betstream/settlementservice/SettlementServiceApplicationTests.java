package com.betstream.settlementservice;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
    "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.autoconfigure.exclude=org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration"
})
@EmbeddedKafka(partitions = 1, topics = {"event-outcomes"})
class SettlementServiceApplicationTests {

    @MockitoBean
    private RocketMQTemplate rocketMQTemplate;

    @Test
    void contextLoads() {
    }
}
