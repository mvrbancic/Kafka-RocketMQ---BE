package com.betstream.settlementservice.rocketmq;

import com.betstream.settlementservice.dto.BetSettlementMessage;
import com.betstream.settlementservice.model.Bet;
import com.betstream.settlementservice.model.BetStatus;
import com.betstream.settlementservice.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
    topic = "${ROCKETMQ_TOPIC_BET_SETTLEMENTS}",
    consumerGroup = "${ROCKETMQ_CONSUMER_GROUP}"
)
public class BetSettlementConsumer implements RocketMQListener<BetSettlementMessage> {

    private final BetRepository betRepository;

    public BetSettlementConsumer(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    @Override
    public void onMessage(BetSettlementMessage message) {
        Bet bet = betRepository.findById(message.getBetId()).orElseThrow();
        BetStatus status = message.getBetWinnerId().equals(message.getEventWinnerId())
            ? BetStatus.WON
            : BetStatus.LOST;
        bet.setStatus(status);
        betRepository.save(bet);
        log.info("Bet {} settled as {}", bet.getBetId(), status);
    }
}
