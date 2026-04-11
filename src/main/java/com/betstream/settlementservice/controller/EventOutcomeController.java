package com.betstream.settlementservice.controller;

import com.betstream.settlementservice.dto.EventOutcomeMessage;
import com.betstream.settlementservice.kafka.EventOutcomeProducer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventOutcomeController {

    private final EventOutcomeProducer eventOutcomeProducer;

    @PostMapping("/outcomes")
    public ResponseEntity<Void> publishOutcome(@Valid @RequestBody EventOutcomeMessage message) {
        eventOutcomeProducer.publish(message);
        return ResponseEntity.accepted().build();
    }
}
