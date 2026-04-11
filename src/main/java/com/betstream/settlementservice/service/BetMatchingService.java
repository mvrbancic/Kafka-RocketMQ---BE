package com.betstream.settlementservice.service;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import com.betstream.settlementservice.model.BetStatus;
import com.betstream.settlementservice.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BetMatchingService {

    private final BetRepository betRepository;

    public List<BetSettlementMessage> findPendingBets(Long eventId, Long eventWinnerId) {
        return betRepository.findByEventIdAndStatus(eventId, BetStatus.PENDING).stream()
            .map(bet -> BetSettlementMessage.builder()
                .betId(bet.getBetId())
                .userId(bet.getUserId())
                .eventId(bet.getEventId())
                .eventMarketId(bet.getEventMarketId())
                .betWinnerId(bet.getEventWinnerId())
                .eventWinnerId(eventWinnerId)
                .betAmount(bet.getBetAmount())
                .build())
            .toList();
    }
}
