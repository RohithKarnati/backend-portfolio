package com.dev.rohith.portfolio.service;

import com.dev.rohith.portfolio.config.CacheConfig;
import com.dev.rohith.portfolio.dto.GithubUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/** Exercises GithubService against a stubbed ExchangeFunction — never calls the real GitHub API. */
class GithubServiceTest {

    private static final String USER = "RohithKarnati";
    private static final String BODY = """
            {"login":"RohithKarnati","public_repos":11,"html_url":"https://github.com/RohithKarnati",
             "created_at":"2022-08-20T00:00:00Z"}""";

    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicReference<ExchangeFunction> behaviour = new AtomicReference<>();

    private CaffeineCacheManager cacheManager;
    private GithubService service;

    @BeforeEach
    void setUp() {
        cacheManager = new CacheConfig().cacheManager();
        WebClient.Builder builder = WebClient.builder().exchangeFunction(request -> {
            calls.incrementAndGet();
            return behaviour.get().exchange(request);
        });
        service = new GithubService(builder, cacheManager, "http://github.test", Duration.ofMillis(200));
    }

    private static ExchangeFunction ok() {
        return request -> Mono.just(ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(BODY)
                .build());
    }

    @Test
    void returnsProfileAndCachesIt() {
        behaviour.set(ok());

        GithubUser first = service.fetchGithubProfile(USER);
        GithubUser second = service.fetchGithubProfile(USER);

        assertThat(first.getLogin()).isEqualTo(USER);
        assertThat(second).isSameAs(first);
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void returnsNullWithoutThrowingWhenGithubErrorsAndNothingIsCached() {
        behaviour.set(request -> Mono.just(ClientResponse.create(HttpStatus.FORBIDDEN).build()));

        assertThatCode(() -> assertThat(service.fetchGithubProfile(USER)).isNull()).doesNotThrowAnyException();
    }

    @Test
    void timesOutInsteadOfHangingWhenGithubIsSlow() {
        behaviour.set(request -> Mono.never());

        long start = System.nanoTime();
        GithubUser result = service.fetchGithubProfile(USER);
        long elapsedMs = Duration.ofNanos(System.nanoTime() - start).toMillis();

        assertThat(result).isNull();
        assertThat(elapsedMs).isLessThan(2_000);
    }

    @Test
    void failuresAreNotCachedSoTheNextRequestRetries() {
        behaviour.set(request -> Mono.error(new RuntimeException("connection refused")));
        assertThat(service.fetchGithubProfile(USER)).isNull();

        behaviour.set(ok());
        assertThat(service.fetchGithubProfile(USER)).isNotNull();
        assertThat(calls.get()).isEqualTo(2);
    }

    @Test
    void servesStaleProfileWhenRefreshFailsAfterCacheExpiry() {
        behaviour.set(ok());
        GithubUser fresh = service.fetchGithubProfile(USER);

        // Simulate the expire-after-write window passing, then GitHub going down.
        cacheManager.getCache(CacheConfig.GITHUB_PROFILE_CACHE).clear();
        behaviour.set(request -> Mono.error(new RuntimeException("connection refused")));

        GithubUser stale = service.fetchGithubProfile(USER);

        assertThat(stale).isNotNull();
        assertThat(stale.getLogin()).isEqualTo(fresh.getLogin());
        assertThat(calls.get()).isEqualTo(2);
    }
}
