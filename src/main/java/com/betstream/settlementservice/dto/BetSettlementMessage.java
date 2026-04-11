package com.betstream.settlementservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BetSettlementMessage {

    private Long betId;
    private Long userId;
    private Long eventId;
    private Long eventMarketId;
    private Long betWinnerId;
    private Long eventWinnerId;
    private BigDecimal betAmount;
}
