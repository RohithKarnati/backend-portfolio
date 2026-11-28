package com.dev.rohith.portfolio.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    public static final String GITHUB_PROFILE_CACHE = "githubProfile";

    @Bean
    public CaffeineCacheManager cacheManager() {

        CaffeineCacheManager manager = new CaffeineCacheManager(GITHUB_PROFILE_CACHE);

        manager.setCaffeine(
                Caffeine.newBuilder()
                        .expireAfterWrite(10, TimeUnit.MINUTES)
                        .maximumSize(100)
        );
        // Never cache a failed lookup: a transient GitHub outage shouldn't pin "unavailable" for 10 minutes.
        manager.setAllowNullValues(false);

        return manager;
    }
}
