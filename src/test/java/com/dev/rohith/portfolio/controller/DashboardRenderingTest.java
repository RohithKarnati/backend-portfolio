package com.dev.rohith.portfolio.controller;

import com.dev.rohith.portfolio.service.GithubService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Renders the real dashboard template and checks the HTML structure, so regressions like
 * head tags leaking into the body or the GitHub section breaking are caught by ./gradlew build.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DashboardRenderingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GithubService githubService;

    private String renderDashboard() throws Exception {
        return mockMvc.perform(get("/"))
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void metaAndTitleTagsLiveInsideHead() throws Exception {
        String html = renderDashboard();

        int headClose = html.indexOf("</head>");
        int bodyOpen = html.indexOf("<body");
        assertThat(headClose).isPositive();
        assertThat(bodyOpen).isGreaterThan(headClose);

        String body = html.substring(bodyOpen);
        assertThat(body).doesNotContain("<meta", "<title", "name=\"description\"", "theme-color");

        String head = html.substring(0, headClose);
        assertThat(head)
                .contains("<title>")
                .contains("name=\"viewport\"")
                .contains("name=\"description\"")
                .contains("name=\"theme-color\"")
                .contains("<title>Rohith Kumar Karnati | Backend Software Engineer (Java / Spring Boot)</title>")
                .contains("property=\"og:title\"")
                .contains("property=\"og:description\"");
    }

    @Test
    void pillListsAreSemanticListItems() throws Exception {
        String html = renderDashboard();

        // Adjacent list items, never bare inline spans that text extractors glue together.
        assertThat(html).containsPattern("<li class=\"pill\">Java</li>\\s*<li class=\"pill\">Spring Boot</li>");
        assertThat(html).doesNotContain("<span class=\"pill\"", "<span class=\"interest-chip\"");
    }

    @Test
    void projectsRenderFeaturedThenLldPracticeThenInProgress() throws Exception {
        String html = renderDashboard();

        int featured = html.indexOf("This Portfolio: a Spring Boot Terminal");
        int practice = html.indexOf("Low-Level Design Practice");
        int inProgress = html.indexOf("URL Shortener with Redis");
        assertThat(featured).isPositive();
        assertThat(practice).isGreaterThan(featured);
        assertThat(inProgress).isGreaterThan(practice);

        // The grouped LLD card links each practice repo.
        assertThat(html).contains("github.com/RohithKarnati/BookMyShow_Clone",
                "github.com/RohithKarnati/ParkingLot", "github.com/RohithKarnati/Snake-And-Ladder");
    }

    @Test
    void contentMatchesEmploymentRecord() throws Exception {
        String html = renderDashboard();

        assertThat(html).contains("Rohith Kumar Karnati", "Feb 2024 — Present", "Software Engineer");
        assertThat(html).doesNotContain("Senior Backend Engineer", "Jan 2024", "Kafka", "CodeVita",
                "Mathematics Club", "Designed a multi");
    }

    @Test
    void githubSectionFallsBackToStaticProfileLinkWhenApiUnavailable() throws Exception {
        when(githubService.fetchGithubProfile(anyString())).thenReturn(null);

        String html = renderDashboard();

        assertThat(html).doesNotContain("GitHub data unavailable");
        assertThat(html).contains("github-card-fallback").contains("View my GitHub profile");
        Matcher links = Pattern.compile("href=\"https://github\\.com/RohithKarnati\"").matcher(html);
        assertThat(links.results().count()).isGreaterThanOrEqualTo(3); // fallback card, contact, footer
    }
}
