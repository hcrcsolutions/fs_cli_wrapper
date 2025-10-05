package com.freeswitch.cli.exception;

public class FreeSwitchException extends RuntimeException {

    public FreeSwitchException(String message) {
        super(message);
    }

    public FreeSwitchException(String message, Throwable cause) {
        super(message, cause);
    }
}
