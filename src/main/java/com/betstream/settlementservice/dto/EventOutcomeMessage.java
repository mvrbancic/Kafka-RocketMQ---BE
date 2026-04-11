package com.betstream.settlementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventOutcomeMessage {

    @NotNull
    private Long eventId;

    @NotBlank
    private String eventName;

    @NotNull
    private Long eventWinnerId;
}
