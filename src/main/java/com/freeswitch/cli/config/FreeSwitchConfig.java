package com.freeswitch.cli.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "freeswitch")
public class FreeSwitchConfig {

    private String cliPath = "/usr/local/freeswitch/bin/fs_cli";
    private String host = "localhost";
    private int port = 8021;
    private String password = "ClueCon";
    private int timeout = 30000; // milliseconds
}
