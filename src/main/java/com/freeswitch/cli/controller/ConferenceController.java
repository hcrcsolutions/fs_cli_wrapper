package com.freeswitch.cli.controller;

import com.freeswitch.cli.dto.*;
import com.freeswitch.cli.service.FreeSwitchCliService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conference")
public class ConferenceController {

    private static final Logger logger = LoggerFactory.getLogger(ConferenceController.class);
    private final FreeSwitchCliService freeSwitchCliService;

    public ConferenceController(FreeSwitchCliService freeSwitchCliService) {
        this.freeSwitchCliService = freeSwitchCliService;
    }

    /**
     * Get all participants in a conference
     */
    @GetMapping("/{conferenceName}/participants")
    public ResponseEntity<ApiResponse> getParticipants(@PathVariable String conferenceName) {
        logger.info("GET request to retrieve participants for conference: {}", conferenceName);

        ConferenceParticipantsResponse response = freeSwitchCliService.getParticipants(conferenceName);

        return ResponseEntity.ok(new ApiResponse(
                true,
                "Successfully retrieved participants",
                response
        ));
    }

    /**
     * Mute or unmute a participant
     */
    @PostMapping("/mute")
    public ResponseEntity<ApiResponse> muteParticipant(@Valid @RequestBody MuteRequest request) {
        logger.info("POST request to mute/unmute participant {} in conference {}",
                request.getParticipantId(), request.getConferenceName());

        freeSwitchCliService.muteParticipant(
                request.getConferenceName(),
                request.getParticipantId(),
                request.getMute()
        );

        String message = request.getMute()
                ? "Participant muted successfully"
                : "Participant unmuted successfully";

        return ResponseEntity.ok(new ApiResponse(true, message));
    }

    /**
     * Kick a participant from conference
     */
    @PostMapping("/kick")
    public ResponseEntity<ApiResponse> kickParticipant(@Valid @RequestBody KickRequest request) {
        logger.info("POST request to kick participant {} from conference {}",
                request.getParticipantId(), request.getConferenceName());

        freeSwitchCliService.kickParticipant(
                request.getConferenceName(),
                request.getParticipantId()
        );

        return ResponseEntity.ok(new ApiResponse(
                true,
                "Participant kicked successfully"
        ));
    }

    /**
     * Close conference and disconnect all participants
     */
    @PostMapping("/{conferenceName}/close")
    public ResponseEntity<ApiResponse> closeConference(@PathVariable String conferenceName) {
        logger.info("POST request to close conference: {}", conferenceName);

        freeSwitchCliService.closeConference(conferenceName);

        return ResponseEntity.ok(new ApiResponse(
                true,
                "Conference closed successfully"
        ));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> health() {
        return ResponseEntity.ok(new ApiResponse(
                true,
                "FreeSWITCH CLI Wrapper is running"
        ));
    }
}
