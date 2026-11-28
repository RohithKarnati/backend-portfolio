package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.util.function.LongSupplier;

/** Real JVM uptime of the server process serving this portfolio. */
@Component
public class UptimeCommand implements TerminalCommand {

    private final LongSupplier uptimeMillis;

    public UptimeCommand() {
        this(() -> ManagementFactory.getRuntimeMXBean().getUptime());
    }

    UptimeCommand(LongSupplier uptimeMillis) {
        this.uptimeMillis = uptimeMillis;
    }

    @Override
    public String name() {
        return "uptime";
    }

    @Override
    public String description() {
        return "How long this portfolio's server has been running";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        return CommandOutput.ok("up " + format(Duration.ofMillis(uptimeMillis.getAsLong())), context.currentPath());
    }

    static String format(Duration d) {
        long days = d.toDays();
        long hours = d.toHoursPart();
        long minutes = d.toMinutesPart();
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append(days == 1 ? " day, " : " days, ");
        }
        if (days > 0 || hours > 0) {
            sb.append(hours).append(':').append(String.format("%02d", minutes));
        } else {
            sb.append(minutes).append(" min");
        }
        return sb.toString();
    }
}
