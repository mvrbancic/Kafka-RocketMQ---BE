package com.betstream.settlementservice.repository;

import com.betstream.settlementservice.model.Bet;
import com.betstream.settlementservice.model.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByEventIdAndStatus(Long eventId, BetStatus status);
}
