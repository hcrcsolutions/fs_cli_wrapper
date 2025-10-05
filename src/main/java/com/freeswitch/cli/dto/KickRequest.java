package com.freeswitch.cli.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KickRequest {
    @NotBlank(message = "Conference name is required")
    private String conferenceName;

    @NotBlank(message = "Participant ID is required")
    private String participantId;
}
