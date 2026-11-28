package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class DateCommand implements TerminalCommand {

    /** Same shape as GNU date's default output, e.g. "Sat Nov 28 17:47:02 UTC 2026". */
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss zzz yyyy", Locale.ENGLISH);

    private final Clock clock;

    public DateCommand() {
        this(Clock.systemUTC());
    }

    DateCommand(Clock clock) {
        this.clock = clock;
    }

    @Override
    public String name() {
        return "date";
    }

    @Override
    public String description() {
        return "Current server date and time (UTC)";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        return CommandOutput.ok(ZonedDateTime.now(clock).withZoneSameInstant(ZoneId.of("UTC")).format(FORMAT), context.currentPath());
    }
}
