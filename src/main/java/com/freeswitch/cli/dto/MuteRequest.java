package com.freeswitch.cli.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MuteRequest {
    @NotBlank(message = "Conference name is required")
    private String conferenceName;

    @NotBlank(message = "Participant ID is required")
    private String participantId;

    @NotNull(message = "Mute status is required")
    private Boolean mute;
}
