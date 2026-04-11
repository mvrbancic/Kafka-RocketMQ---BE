package com.betstream.settlementservice.seed;

import com.betstream.settlementservice.model.Bet;
import com.betstream.settlementservice.model.BetStatus;
import com.betstream.settlementservice.repository.BetRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder {

    private final BetRepository betRepository;

    private static final BigDecimal[] AMOUNTS = {
        BigDecimal.TEN,
        new BigDecimal("25"),
        new BigDecimal("50"),
        new BigDecimal("75"),
        new BigDecimal("100")
    };

    @PostConstruct
    public void init() {
        List<Bet> bets = new ArrayList<>();
        int index = 0;
        for (long eventId = 1; eventId <= 5; eventId++) {
            for (long userId = 1; userId <= 10; userId++) {
                for (int i = 0; i < 2; i++) {
                    bets.add(Bet.builder()
                        .userId(userId)
                        .eventId(eventId)
                        .eventMarketId((long) (index % 3) + 1)
                        .eventWinnerId((long) (index % 2) + 1)
                        .betAmount(AMOUNTS[index % 5])
                        .status(BetStatus.PENDING)
                        .build());
                    index++;
                }
            }
        }
        betRepository.saveAll(bets);
        log.info("Seeded {} bets", bets.size());
    }
}
