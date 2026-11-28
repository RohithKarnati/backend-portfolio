package com.dev.rohith.portfolio.service;

import com.dev.rohith.portfolio.config.CacheConfig;
import com.dev.rohith.portfolio.dto.GithubUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fetches the public GitHub profile shown on the dashboard.
 *
 * <ul>
 *   <li>Fresh responses are kept in the Caffeine-backed {@value CacheConfig#GITHUB_PROFILE_CACHE}
 *       cache (expire-after-write), so GitHub is called at most once per expiry window.</li>
 *   <li>Every call is bounded by a short timeout so a slow GitHub API cannot stall page rendering.</li>
 *   <li>If a refresh fails or times out, the last successful response is served (stale-on-error).
 *       Only when nothing has ever been fetched does this return {@code null}.</li>
 * </ul>
 *
 * Failures are deliberately never cached, so the next request retries GitHub.
 */
@Service
public class GithubService {

    private static final Logger log = LoggerFactory.getLogger(GithubService.class);

    private final WebClient webClient;
    private final Cache freshCache;
    private final Duration timeout;
    private final Map<String, GithubUser> lastKnownGood = new ConcurrentHashMap<>();

    public GithubService(WebClient.Builder builder,
                         CacheManager cacheManager,
                         @Value("${portfolio.github.base-url:https://api.github.com}") String baseUrl,
                         @Value("${portfolio.github.timeout:3s}") Duration timeout) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.freshCache = Objects.requireNonNull(cacheManager.getCache(CacheConfig.GITHUB_PROFILE_CACHE),
                "Missing cache: " + CacheConfig.GITHUB_PROFILE_CACHE);
        this.timeout = timeout;
    }

    /**
     * Returns the GitHub profile for the given username: fresh from cache, fresh from GitHub,
     * or the last known good value if GitHub is unavailable. Returns {@code null} only if GitHub
     * has never been reachable since startup; callers must handle that case.
     */
    public GithubUser fetchGithubProfile(String username) {
        GithubUser cached = freshCache.get(username, GithubUser.class);
        if (cached != null) {
            return cached;
        }

        try {
            GithubUser user = webClient.get()
                    .uri("/users/{username}", username)
                    .retrieve()
                    .bodyToMono(GithubUser.class)
                    .timeout(timeout)
                    .block();
            if (user != null) {
                freshCache.put(username, user);
                lastKnownGood.put(username, user);
                return user;
            }
        } catch (Exception e) {
            log.warn("Failed to fetch GitHub profile for '{}': {}", username, e.toString());
        }

        GithubUser stale = lastKnownGood.get(username);
        if (stale != null) {
            log.info("Serving stale GitHub profile for '{}'", username);
        }
        return stale;
    }
}
