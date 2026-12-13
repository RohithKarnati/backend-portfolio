package com.dev.rohith.portfolio.developer.service;

import com.dev.rohith.portfolio.developer.dto.TerminalRequest;
import com.dev.rohith.portfolio.developer.dto.TerminalResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs a few terminal commands once at startup, so the first visitor's command doesn't pay for
 * class loading, JSON (de)serialiser setup and the GitHub cache fill. Calls the service directly
 * rather than over HTTP, so warm-up never shows up in the `metrics` request counts or p95.
 */
@Component
public class TerminalWarmup {

    private static final Logger log = LoggerFactory.getLogger(TerminalWarmup.class);
    private static final String HOME = "/home/rohith";
    private static final List<String> COMMANDS = List.of("help", "whoami", "ls", "projects", "github", "metrics");

    private final TerminalService terminalService;
    private final ObjectMapper objectMapper;

    public TerminalWarmup(TerminalService terminalService, ObjectMapper objectMapper) {
        this.terminalService = terminalService;
        this.objectMapper = objectMapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUp() {
        long start = System.nanoTime();
        try {
            for (String command : COMMANDS) {
                TerminalRequest request = objectMapper.readValue(
                        objectMapper.writeValueAsString(new TerminalRequest(command, HOME)), TerminalRequest.class);
                TerminalResponse response = terminalService.run(request);
                objectMapper.writeValueAsString(response);
            }
            log.info("Terminal warm-up finished in {} ms", (System.nanoTime() - start) / 1_000_000);
        } catch (Exception e) {
            // Warm-up is best effort: never stop the app from starting.
            log.warn("Terminal warm-up skipped: {}", e.toString());
        }
    }
}
