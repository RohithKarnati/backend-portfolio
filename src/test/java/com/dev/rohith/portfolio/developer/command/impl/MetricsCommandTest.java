package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.HealthEndpoint;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MetricsCommandTest {

    @Test
    void reportsRequestCountsLatencyAndUptimeFromMicrometer() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        Timer terminal = Timer.builder(MetricsCommand.HTTP_REQUESTS)
                .tags("uri", MetricsCommand.TERMINAL_URI, "method", "POST", "status", "200")
                .publishPercentiles(0.95)
                .register(registry);
        for (int i = 1; i <= 100; i++) {
            terminal.record(Duration.ofMillis(i));
        }
        Timer.builder(MetricsCommand.HTTP_REQUESTS).tags("uri", "/", "method", "GET", "status", "200")
                .register(registry).record(Duration.ofMillis(5));

        HealthEndpoint health = mock(HealthEndpoint.class);
        when(health.health()).thenThrow(new IllegalStateException("not needed"));

        String out = new MetricsCommand(registry, health, () -> Duration.ofMinutes(90).toMillis())
                .execute(new CommandContext("/home/rohith", List.of()))
                .output();

        assertThat(out)
                .contains("Uptime          1:30")
                .contains("HTTP requests   101 served since start")
                .contains("Terminal API    100 commands, mean 51 ms")
                .containsPattern("p95 9\\d ms")
                .contains("max 100 ms")
                .contains("Status          UNKNOWN");
    }

    @Test
    void showsNotAvailableBeforeAnyTraffic() {
        HealthEndpoint health = mock(HealthEndpoint.class);
        when(health.health()).thenThrow(new IllegalStateException());

        String out = new MetricsCommand(new SimpleMeterRegistry(), health, () -> 0L)
                .execute(new CommandContext("/home/rohith", List.of()))
                .output();

        assertThat(out).contains("Terminal API    0 commands, mean n/a, p95 n/a, max n/a");
    }
}
