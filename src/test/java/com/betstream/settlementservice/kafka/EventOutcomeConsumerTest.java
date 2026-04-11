package com.betstream.settlementservice.kafka;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import com.betstream.settlementservice.dto.EventOutcomeMessage;
import com.betstream.settlementservice.rocketmq.BetSettlementProducer;
import com.betstream.settlementservice.service.BetMatchingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventOutcomeConsumerTest {

    @Mock
    private BetMatchingService betMatchingService;

    @Mock
    private BetSettlementProducer betSettlementProducer;

    @InjectMocks
    private EventOutcomeConsumer consumer;

    @Test
    void consume_callsMatchingServiceWithCorrectArgs() {
        EventOutcomeMessage message = EventOutcomeMessage.builder()
            .eventId(1L)
            .eventName("Team A vs Team B")
            .eventWinnerId(1L)
            .build();
        when(betMatchingService.findPendingBets(1L, 1L)).thenReturn(List.of());

        consumer.consume(message);

        verify(betMatchingService).findPendingBets(1L, 1L);
    }

    @Test
    void consume_publishesOneMessagePerBet() {
        EventOutcomeMessage message = EventOutcomeMessage.builder()
            .eventId(2L)
            .eventName("Team C vs Team D")
            .eventWinnerId(2L)
            .build();
        List<BetSettlementMessage> settlements = List.of(
            BetSettlementMessage.builder().betId(1L).build(),
            BetSettlementMessage.builder().betId(2L).build()
        );
        when(betMatchingService.findPendingBets(2L, 2L)).thenReturn(settlements);

        consumer.consume(message);

        verify(betSettlementProducer, times(2)).publish(any());
    }
}
