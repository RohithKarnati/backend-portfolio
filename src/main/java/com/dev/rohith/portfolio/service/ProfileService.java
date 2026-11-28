package com.dev.rohith.portfolio.service;

import com.dev.rohith.portfolio.dto.ExperienceEntry;
import com.dev.rohith.portfolio.dto.GithubUser;
import com.dev.rohith.portfolio.dto.NoteEntry;
import com.dev.rohith.portfolio.dto.ProjectEntry;
import com.dev.rohith.portfolio.dto.TechCategory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProfileService {

    public static final String GITHUB_USERNAME = "RohithKarnati";
    public static final String GITHUB_PROFILE_URL = "https://github.com/" + GITHUB_USERNAME;

    private static final String NAME = "Rohith Kumar";
    private static final String ROLE = "Senior Backend Engineer";
    private static final String FOCUS = "Performance & Scalability";
    private static final String LOCATION = "Bengaluru, India";
    private static final String EMAIL = "rohithkumar0902@gmail.com";
    private static final String LINKEDIN_URL = "https://www.linkedin.com/in/rohithkarnati";

    private final GithubService githubService;

    public ProfileService(GithubService githubService) {
        this.githubService = githubService;
    }

    public Map<String, Object> getProfile() {
        Map<String, Object> response = new HashMap<>();

        response.put("name", NAME);
        response.put("role", ROLE);
        response.put("focus", FOCUS);
        response.put("location", LOCATION);

        GithubUser github = getGithubProfile();
        response.put("github", github);
        // Static fallback so GitHub links work even when the GitHub API is unavailable.
        response.put("githubProfileUrl", github != null && github.getHtml_url() != null
                ? github.getHtml_url() : GITHUB_PROFILE_URL);
        response.put("experience", getExperience());
        response.put("projects", getProjects());
        response.put("notes", getNotes());
        response.put("techStack", getTechStack());
        response.put("certifications", getCertifications());
        response.put("generatedAt", Instant.now());

        return response;
    }

    public String getName() {
        return NAME;
    }

    public String getRole() {
        return ROLE;
    }

    public String getFocus() {
        return FOCUS;
    }

    public String getLocation() {
        return LOCATION;
    }

    public String getEmail() {
        return EMAIL;
    }

    public String getLinkedinUrl() {
        return LINKEDIN_URL;
    }

    public GithubUser getGithubProfile() {
        return githubService.fetchGithubProfile(GITHUB_USERNAME);
    }

    /** Plain-text professional narrative, used by Developer Mode (about.txt / `about`). */
    public String getAboutText() {
        return """
                I'm Rohith Kumar, a Senior Backend Engineer with 5+ years of experience
                building and scaling high-performance distributed systems — designing
                microservices that handle 1,500+ RPS and support 500+ downstream clients
                across three regions at <150 ms average latency.

                My focus is backend systems end-to-end: Java, Spring Boot, databases,
                distributed systems, OAuth2, mTLS, observability and cloud-native
                engineering, plus the Linux and deployment infrastructure that keeps
                production systems running under load.

                I hold a B.E. in Electronics & Communication Engineering and I'm currently
                a Senior Backend Engineer working on Morgan Stanley's Datalink platform —
                a microservices data-abstraction layer serving 500+ downstream clients at
                <150 ms average latency and distributing 50M+ rows per day.""";
    }

    /** Employment / deployment history, sourced from resume. */
    public List<ExperienceEntry> getExperience() {
        return List.of(
                new ExperienceEntry(
                        "PRODUCTION",
                        "Senior Backend Engineer",
                        "Morgan Stanley — FTC via Wissen Technology, Bengaluru",
                        "Jan 2024 — Present",
                        List.of(
                                "Designed a multi-layered microservices architecture serving 500+ downstream clients across three regions (Tokyo, London and New York), sustaining 1,500+ RPS at <150 ms average latency.",
                                "Re-engineered a blocking REST endpoint into a streaming bulk service handling 10,000+ identifiers per request, delivering a 300%+ throughput improvement.",
                                "Operated the production Linux fleet and end-to-end CI/CD with Docker and Jenkins across three regions.",
                                "Shipped production releases for a platform distributing 50M+ rows per day.",
                                "Built OpenTelemetry and Loki observability with Autosys health monitoring to detect unhealthy instances before customer impact."
                        ),
                        false
                ),
                new ExperienceEntry(
                        "ARCHIVED",
                        "Programmer Analyst",
                        "Cognizant Technology Solutions — Client: ING Bank, Hyderabad",
                        "Jul 2021 — Aug 2023",
                        List.of(
                                // TODO(Rohith): add the stack used and who used this tab / what it replaced or sped up.
                                "Built a Documentation workflow tab guiding users through the Credit and Approval stages of loan applications.",
                                // TODO(Rohith): add the database, request volume, or a concrete outcome (e.g. a manual process removed).
                                "Developed RESTful CRUD endpoints for employee and customer records with Spring MVC and stored procedures, structured with SOLID principles and design patterns (Singleton, Factory, Builder).",
                                // TODO(Rohith): add team size, sprint length, or a delivery outcome from your Scrum Master stint.
                                "Served as Scrum Master for a stint, running story refinement and sprint planning in an Agile/Scrum team."
                        ),
                        false
                ),
                new ExperienceEntry(
                        "ARCHIVED",
                        "Software Testing Intern",
                        "Cognizant Technology Solutions",
                        "Mar 2021 — May 2021",
                        List.of(
                                "Completed a software testing training program covering testing methodologies, processes and tooling."
                        ),
                        false
                )
        );
    }

    public static final String PROJECT_CATEGORY_FEATURED = "Featured";
    public static final String PROJECT_CATEGORY_FUNDAMENTALS = "Practice / Fundamentals";

    /** Portfolio projects, sourced from resume + this repository itself. */
    public List<ProjectEntry> getProjects() {
        return List.of(
                // TODO(Rohith): set the GitHub URL and flip placeholder to false once the repo is public.
                // TODO(Rohith): add measured benchmark results (e.g. redirect p50/p99, RPS) to the approach
                //               text once you have them. Don't publish numbers until they're measured.
                new ProjectEntry(
                        "URL Shortener with Redis",
                        PROJECT_CATEGORY_FEATURED,
                        "A URL shortening service with Redis-backed redirects. Work in progress.",
                        "Redirects are read-heavy and latency-sensitive, so the lookup path should stay fast "
                                + "as traffic grows.",
                        "Spring Boot service using Redis for short-code lookups, with the full stack runnable "
                                + "locally via Docker Compose. Design notes and benchmark results will be added here.",
                        List.of("Java 21", "Spring Boot", "Redis", "Docker Compose"),
                        null,
                        true
                ),
                new ProjectEntry(
                        "Book My Show Clone",
                        PROJECT_CATEGORY_FUNDAMENTALS,
                        "A ticket-booking domain model built around clean Low-Level Design and OOP principles.",
                        "Wanted to practice designing a scalable booking system with proper LLD instead of a monolithic CRUD app.",
                        "Modeled the booking domain — movies, shows, seats, payments — as JPA entities with Spring Boot "
                                + "and Spring Data JPA against MySQL, applying LLD principles to keep the entity "
                                + "relationships clean.",
                        List.of("Java", "Spring Boot", "Low-Level Design", "MySQL"),
                        "https://github.com/RohithKarnati/BookMyShow_Clone",
                        false
                ),
                new ProjectEntry(
                        "Parking Lot System",
                        PROJECT_CATEGORY_FUNDAMENTALS,
                        "A backend service that manages parking allocation and vacant-spot search for a multi-level lot.",
                        "Needed an OOP-modeled system to track vehicles, spot availability and payments without ad-hoc logic.",
                        "Modeled the domain in Java with data structures for fast spot lookup, backed by a MySQL "
                                + "schema for vehicle records and transactions.",
                        List.of("Java", "MySQL", "OOP"),
                        "https://github.com/RohithKarnati/ParkingLot",
                        false
                ),
                new ProjectEntry(
                        "Snake and Ladder",
                        PROJECT_CATEGORY_FUNDAMENTALS,
                        "A command-line implementation of Snake and Ladder with full game-state management.",
                        "Wanted a small, self-contained project to practice clean OOP game logic end-to-end.",
                        "Built the board, dice and player-turn logic in Java, exposed through a CLI, "
                                + "with tests to catch rule-adherence bugs.",
                        List.of("Java", "OOP"),
                        "https://github.com/RohithKarnati/Snake-And-Ladder",
                        false
                ),
                new ProjectEntry(
                        "Backend Portfolio Platform",
                        PROJECT_CATEGORY_FUNDAMENTALS,
                        "The backend behind this site — a Spring Boot service that renders a "
                                + "server-side dashboard and exposes a small REST API.",
                        "Wanted a personal site that reflects backend engineering work instead "
                                + "of a templated frontend showcase.",
                        "Server-rendered with Thymeleaf, GitHub profile data fetched via a "
                                + "reactive WebClient and cached with Caffeine to avoid hitting "
                                + "GitHub's rate limits on every page load. Clean controller / "
                                + "service / DTO separation.",
                        List.of("Java 21", "Spring Boot", "WebFlux", "Caffeine", "Thymeleaf", "Gradle"),
                        "https://github.com/RohithKarnati/backend-portfolio",
                        false
                )
        );
    }

    /** Longer-form write-ups. DRAFT entries are titled but not yet written. */
    public List<NoteEntry> getNotes() {
        return List.of(
                // TODO(Rohith): write the full post, then flip status to "PUBLISHED" and link it. Sections:
                //   1. Problem: the one-identifier-per-request endpoint and the downstream demand that outgrew it
                //   2. Why the blocking RestTemplate call was the bottleneck (what load testing showed)
                //   3. Streaming design: how the bulk service streams the response instead of buffering it
                //   4. Batching: how identifiers are grouped per request / per DB round-trip
                //   5. Backpressure: what happens when a consumer reads slower than you produce
                //   6. Memory trade-offs: buffering vs streaming, heap profile, limits you chose
                //   7. Before/after results: use only measured numbers (the confirmed 300%+ figure;
                //      add others only once you've verified them)
                new NoteEntry(
                        "DRAFT",
                        "Re-engineering a blocking REST endpoint into a streaming bulk service",
                        "A synchronous, one-identifier-per-request endpoint became a throughput "
                                + "ceiling as downstream demand grew. This post covers re-engineering it "
                                + "into a streaming bulk service handling 10,000+ identifiers per request, "
                                + "delivering a 300%+ throughput improvement, and the batching, "
                                + "backpressure and memory trade-offs involved."
                )
        );
    }

    /** Tech stack, grouped by category, sourced from resume. */
    public List<TechCategory> getTechStack() {
        return List.of(
                new TechCategory("Backend", List.of("Java", "Spring Boot", "Spring MVC", "Microservices", "JPA / Hibernate")),
                new TechCategory("APIs & Security", List.of("REST APIs", "OAuth2 / OIDC", "JWT", "mTLS")),
                new TechCategory("Messaging & Streaming", List.of("Kafka", "Kafka Streams", "GlobalKTable")),
                new TechCategory("Data & Caching", List.of("SingleStore", "MSSQL", "MongoDB", "Sybase", "MySQL", "Redis")),
                new TechCategory("Cloud & DevOps", List.of("Azure", "Docker", "Jenkins", "CI/CD", "Linux")),
                new TechCategory("Observability", List.of("OpenTelemetry", "Loki", "Autosys")),
                new TechCategory("Engineering", List.of("DSA", "Low-Level Design", "Design Patterns", "Multithreading", "Distributed Systems"))
        );
    }

    /** Certifications, sourced from resume. Rendered as a single compact line on the dashboard. */
    public List<Map<String, String>> getCertifications() {
        return List.of(
                Map.of("name", "DSA (Scaler)", "url", "https://moonshot.scaler.com/s/sl/fDVWC5kDGe"),
                Map.of("name", "Java (Scaler)", "url", "https://moonshot.scaler.com/s/sl/imcQfqYo1F"),
                Map.of("name", "Databases & SQL (Scaler)", "url", "https://moonshot.scaler.com/s/sl/zhjJkPHZCy"),
                Map.of("name", "Back-End Development (Meta)", "url", "https://www.coursera.org/account/accomplishments/certificate/64U7TVP9DTU7")
        );
    }

}
