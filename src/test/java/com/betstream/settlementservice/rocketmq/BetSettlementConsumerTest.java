package com.betstream.settlementservice.rocketmq;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import com.betstream.settlementservice.model.Bet;
import com.betstream.settlementservice.model.BetStatus;
import com.betstream.settlementservice.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BetSettlementConsumerTest {

    @Mock
    private BetRepository betRepository;

    @InjectMocks
    private BetSettlementConsumer consumer;

    @Test
    void onMessage_winnersMatch_setsBetToWon() {
        Bet bet = Bet.builder().betId(1L).status(BetStatus.PENDING).build();
        when(betRepository.findById(1L)).thenReturn(Optional.of(bet));
        BetSettlementMessage message = BetSettlementMessage.builder()
            .betId(1L).betWinnerId(1L).eventWinnerId(1L).build();

        consumer.onMessage(message);

        ArgumentCaptor<Bet> captor = ArgumentCaptor.forClass(Bet.class);
        verify(betRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(BetStatus.WON);
    }

    @Test
    void onMessage_winnersDiffer_setsBetToLost() {
        Bet bet = Bet.builder().betId(2L).status(BetStatus.PENDING).build();
        when(betRepository.findById(2L)).thenReturn(Optional.of(bet));
        BetSettlementMessage message = BetSettlementMessage.builder()
            .betId(2L).betWinnerId(1L).eventWinnerId(2L).build();

        consumer.onMessage(message);

        ArgumentCaptor<Bet> captor = ArgumentCaptor.forClass(Bet.class);
        verify(betRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(BetStatus.LOST);
    }
}
