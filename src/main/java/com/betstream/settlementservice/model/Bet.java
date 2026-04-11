package com.betstream.settlementservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long betId;

    private Long userId;
    private Long eventId;
    private Long eventMarketId;
    private Long eventWinnerId;
    private BigDecimal betAmount;

    @Enumerated(EnumType.STRING)
    private BetStatus status;
}
