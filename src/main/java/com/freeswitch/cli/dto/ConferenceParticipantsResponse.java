package com.freeswitch.cli.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceParticipantsResponse {
    private String conferenceName;
    private int participantCount;
    private List<ConferenceParticipantDto> participants;
}
