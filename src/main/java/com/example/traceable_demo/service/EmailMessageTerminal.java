package com.example.traceable_demo.service;

import com.example.traceable_demo.annotations.Traceable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Traceable // method boundaries will be logged at the TRACE level by default
@Service
public class EmailMessageTerminal implements MessageTerminal {
    @Override
    public void sendMessage(String message) {
        log.debug("Sending message: {}", message);
    }

    // this method's boundaries will be logged at the DEBUG level instead
    @Traceable(level = Traceable.LogLevel.DEBUG)
    @Override
    public void receiveMessage(String message) {
        log.debug("Received message: {}", message);
    }
}
