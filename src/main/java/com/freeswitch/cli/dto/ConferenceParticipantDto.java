package com.freeswitch.cli.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceParticipantDto {
    private String id;
    private String uuid;
    private String callerIdName;
    private String callerIdNumber;
    private boolean muted;
    private boolean deaf;
    private String joinTime;
}
