package com.betstream.settlementservice.service;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import com.betstream.settlementservice.model.Bet;
import com.betstream.settlementservice.model.BetStatus;
import com.betstream.settlementservice.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BetMatchingServiceTest {

    @Mock
    private BetRepository betRepository;

    @InjectMocks
    private BetMatchingService service;

    @Test
    void findPendingBets_returnsMappedMessages() {
        Bet bet1 = Bet.builder().betId(1L).userId(1L).eventId(1L)
            .eventMarketId(1L).eventWinnerId(1L).betAmount(new BigDecimal("50")).status(BetStatus.PENDING).build();
        Bet bet2 = Bet.builder().betId(2L).userId(2L).eventId(1L)
            .eventMarketId(2L).eventWinnerId(2L).betAmount(new BigDecimal("25")).status(BetStatus.PENDING).build();
        when(betRepository.findByEventIdAndStatus(1L, BetStatus.PENDING)).thenReturn(List.of(bet1, bet2));

        List<BetSettlementMessage> result = service.findPendingBets(1L, 1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getBetId()).isEqualTo(1L);
        assertThat(result.get(0).getBetWinnerId()).isEqualTo(1L);
        assertThat(result.get(0).getEventWinnerId()).isEqualTo(1L);
        assertThat(result.get(1).getBetId()).isEqualTo(2L);
        assertThat(result.get(1).getBetWinnerId()).isEqualTo(2L);
        assertThat(result.get(1).getEventWinnerId()).isEqualTo(1L);
    }

    @Test
    void findPendingBets_noBets_returnsEmptyList() {
        when(betRepository.findByEventIdAndStatus(99L, BetStatus.PENDING)).thenReturn(List.of());

        List<BetSettlementMessage> result = service.findPendingBets(99L, 1L);

        assertThat(result).isEmpty();
    }
}
