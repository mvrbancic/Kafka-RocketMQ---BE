package com.betstream.settlementservice.controller;

import com.betstream.settlementservice.kafka.EventOutcomeProducer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventOutcomeController.class)
class EventOutcomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventOutcomeProducer eventOutcomeProducer;

    @Test
    void postOutcome_validRequest_returns202() throws Exception {
        mockMvc.perform(post("/api/events/outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"eventId": 1, "eventName": "Team A vs Team B", "eventWinnerId": 1}
                    """))
            .andExpect(status().isAccepted());
    }

    @Test
    void postOutcome_missingEventId_returns400() throws Exception {
        mockMvc.perform(post("/api/events/outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"eventName": "Team A vs Team B", "eventWinnerId": 1}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void postOutcome_missingEventName_returns400() throws Exception {
        mockMvc.perform(post("/api/events/outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"eventId": 1, "eventWinnerId": 1}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void postOutcome_missingEventWinnerId_returns400() throws Exception {
        mockMvc.perform(post("/api/events/outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"eventId": 1, "eventName": "Team A vs Team B"}
                    """))
            .andExpect(status().isBadRequest());
    }
}
