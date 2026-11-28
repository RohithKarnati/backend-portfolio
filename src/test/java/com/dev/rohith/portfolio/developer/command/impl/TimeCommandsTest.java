package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeCommandsTest {

    private static final CommandContext CTX = new CommandContext("/home/rohith", List.of());

    @Test
    void dateUsesGnuStyleFormat() {
        Clock fixed = Clock.fixed(Instant.parse("2026-11-28T17:47:02Z"), ZoneOffset.UTC);

        assertThat(new DateCommand(fixed).execute(CTX).output()).isEqualTo("Sat Nov 28 17:47:02 UTC 2026");
    }

    @Test
    void uptimeFormatsMinutesHoursAndDays() {
        assertThat(UptimeCommand.format(Duration.ofMinutes(7))).isEqualTo("7 min");
        assertThat(UptimeCommand.format(Duration.ofHours(3).plusMinutes(5))).isEqualTo("3:05");
        assertThat(UptimeCommand.format(Duration.ofDays(2).plusHours(1).plusMinutes(9))).isEqualTo("2 days, 1:09");
        assertThat(new UptimeCommand(() -> 60_000).execute(CTX).output()).isEqualTo("up 1 min");
    }
}
