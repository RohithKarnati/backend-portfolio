package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/**
 * Live numbers for the server answering this request, read from Micrometer's
 * {@code http.server.requests} timers (recorded automatically by Spring MVC) and JVM meters.
 * The p95 comes from the percentile configured for that meter in application.yaml, so it
 * covers a rolling window rather than all time.
 */
@Component
public class MetricsCommand implements TerminalCommand {

    static final String HTTP_REQUESTS = "http.server.requests";
    static final String TERMINAL_URI = "/api/developer/terminal";

    private final MeterRegistry registry;
    private final HealthEndpoint healthEndpoint;
    private final LongSupplier uptimeMillis;

    @Autowired
    public MetricsCommand(MeterRegistry registry, HealthEndpoint healthEndpoint) {
        this(registry, healthEndpoint, () -> ManagementFactory.getRuntimeMXBean().getUptime());
    }

    MetricsCommand(MeterRegistry registry, HealthEndpoint healthEndpoint, LongSupplier uptimeMillis) {
        this.registry = registry;
        this.healthEndpoint = healthEndpoint;
        this.uptimeMillis = uptimeMillis;
    }

    @Override
    public String name() {
        return "metrics";
    }

    @Override
    public String description() {
        return "Live server metrics: requests, p95 latency, uptime";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        Collection<Timer> all = registry.find(HTTP_REQUESTS).timers();
        Collection<Timer> terminal = registry.find(HTTP_REQUESTS).tag("uri", TERMINAL_URI).timers();

        String output = """
                PORTFOLIO METRICS (live, from Micrometer)
                =========================================

                Status          %s
                Uptime          %s

                HTTP requests   %d served since start
                Terminal API    %d commands, mean %s, p95 %s, max %s

                JVM heap        %s used of %s
                Live threads    %s

                (This command's own request is recorded after it returns.)""".formatted(
                status(),
                UptimeCommand.format(Duration.ofMillis(uptimeMillis.getAsLong())),
                count(all),
                count(terminal),
                millis(mean(terminal)),
                millis(p95(terminal)),
                millis(max(terminal)),
                megabytes(sumGauge("jvm.memory.used", "heap")),
                megabytes(sumGauge("jvm.memory.max", "heap")),
                gaugeAsInt("jvm.threads.live"));

        return CommandOutput.ok(output, context.currentPath());
    }

    private String status() {
        try {
            return healthEndpoint.health().getStatus().getCode();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    private static long count(Collection<Timer> timers) {
        return timers.stream().mapToLong(Timer::count).sum();
    }

    /** Count-weighted mean across the timers (one per method/status/outcome combination). */
    private static double mean(Collection<Timer> timers) {
        long count = count(timers);
        if (count == 0) {
            return Double.NaN;
        }
        double total = timers.stream().mapToDouble(t -> t.totalTime(TimeUnit.MILLISECONDS)).sum();
        return total / count;
    }

    private static double max(Collection<Timer> timers) {
        return timers.stream().mapToDouble(t -> t.max(TimeUnit.MILLISECONDS)).max().orElse(Double.NaN);
    }

    /**
     * p95 of the busiest timer. Percentiles can't be merged across timers exactly, and for the
     * terminal API nearly all traffic is the single POST/200 timer, so it is the honest number.
     * Micrometer's percentile is a histogram approximation that can land just above the observed
     * max, so it is capped at that timer's max.
     */
    private static double p95(Collection<Timer> timers) {
        return timers.stream()
                .filter(t -> t.count() > 0)
                .max((a, b) -> Long.compare(a.count(), b.count()))
                .flatMap(t -> Arrays.stream(t.takeSnapshot().percentileValues())
                        .filter(v -> Math.abs(v.percentile() - 0.95) < 1e-9)
                        .map(v -> Math.min(v.value(TimeUnit.MILLISECONDS), t.max(TimeUnit.MILLISECONDS)))
                        .findFirst())
                .orElse(Double.NaN);
    }

    private double sumGauge(String name, String area) {
        Collection<Gauge> gauges = registry.find(name).tag("area", area).gauges();
        if (gauges.isEmpty()) {
            return Double.NaN;
        }
        return gauges.stream().mapToDouble(Gauge::value).filter(v -> v >= 0).sum();
    }

    private String gaugeAsInt(String name) {
        Gauge gauge = registry.find(name).gauge();
        return gauge == null ? "n/a" : String.valueOf((long) gauge.value());
    }

    static String millis(double ms) {
        if (Double.isNaN(ms)) {
            return "n/a";
        }
        return ms < 10 ? String.format("%.1f ms", ms) : String.format("%.0f ms", ms);
    }

    static String megabytes(double bytes) {
        if (Double.isNaN(bytes) || bytes <= 0) {
            return "n/a";
        }
        return String.format("%.0f MB", bytes / (1024 * 1024));
    }
}
