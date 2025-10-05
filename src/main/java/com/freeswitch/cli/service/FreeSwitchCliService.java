package com.freeswitch.cli.service;

import com.freeswitch.cli.config.FreeSwitchConfig;
import com.freeswitch.cli.dto.ConferenceParticipantDto;
import com.freeswitch.cli.dto.ConferenceParticipantsResponse;
import com.freeswitch.cli.exception.FreeSwitchException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class FreeSwitchCliService {

    private static final Logger logger = LoggerFactory.getLogger(FreeSwitchCliService.class);
    private final FreeSwitchConfig config;

    public FreeSwitchCliService(FreeSwitchConfig config) {
        this.config = config;
    }

    /**
     * Execute fs_cli command
     */
    private String executeCommand(String command) {
        logger.info("Executing fs_cli command: {}", command);

        List<String> cmdList = new ArrayList<>();
        cmdList.add(config.getCliPath());
        cmdList.add("-H");
        cmdList.add(config.getHost());
        cmdList.add("-P");
        cmdList.add(String.valueOf(config.getPort()));
        cmdList.add("-p");
        cmdList.add(config.getPassword());
        cmdList.add("-x");
        cmdList.add(command);

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(cmdList);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(config.getTimeout(), TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroy();
                throw new FreeSwitchException("Command execution timeout");
            }

            int exitCode = process.exitValue();
            String result = output.toString().trim();

            logger.debug("Command output: {}", result);

            if (exitCode != 0) {
                throw new FreeSwitchException("Command failed with exit code " + exitCode + ": " + result);
            }

            return result;

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FreeSwitchException("Failed to execute fs_cli command", e);
        }
    }

    /**
     * Get list of participants in a conference
     */
    public ConferenceParticipantsResponse getParticipants(String conferenceName) {
        logger.info("Getting participants for conference: {}", conferenceName);

        String command = "conference " + conferenceName + " list";
        String output = executeCommand(command);

        List<ConferenceParticipantDto> participants = parseParticipants(output);

        return new ConferenceParticipantsResponse(
                conferenceName,
                participants.size(),
                participants
        );
    }

    /**
     * Parse participant list from fs_cli output
     */
    private List<ConferenceParticipantDto> parseParticipants(String output) {
        List<ConferenceParticipantDto> participants = new ArrayList<>();

        if (output == null || output.isEmpty() || output.contains("Conference not found")) {
            return participants;
        }

        String[] lines = output.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("Conference") || line.contains("+++")) {
                continue;
            }

            // Parse line format: ID;uuid;caller_id_name;caller_id_number;...;flags
            String[] parts = line.split(";");
            if (parts.length >= 4) {
                ConferenceParticipantDto participant = new ConferenceParticipantDto();
                participant.setId(parts[0].trim());
                participant.setUuid(parts.length > 1 ? parts[1].trim() : "");
                participant.setCallerIdName(parts.length > 2 ? parts[2].trim() : "");
                participant.setCallerIdNumber(parts.length > 3 ? parts[3].trim() : "");

                // Check flags for muted/deaf status
                String flags = parts.length > 7 ? parts[7].trim() : "";
                participant.setMuted(flags.contains("m"));
                participant.setDeaf(flags.contains("d"));

                participants.add(participant);
            }
        }

        return participants;
    }

    /**
     * Mute or unmute a participant
     */
    public void muteParticipant(String conferenceName, String participantId, boolean mute) {
        logger.info("{}muting participant {} in conference {}",
                mute ? "M" : "Unm", participantId, conferenceName);

        String action = mute ? "mute" : "unmute";
        String command = "conference " + conferenceName + " " + action + " " + participantId;
        executeCommand(command);
    }

    /**
     * Kick a participant from conference
     */
    public void kickParticipant(String conferenceName, String participantId) {
        logger.info("Kicking participant {} from conference {}", participantId, conferenceName);

        String command = "conference " + conferenceName + " kick " + participantId;
        executeCommand(command);
    }

    /**
     * Close conference for all participants
     */
    public void closeConference(String conferenceName) {
        logger.info("Closing conference: {}", conferenceName);

        String command = "conference " + conferenceName + " hup all";
        executeCommand(command);
    }
}
