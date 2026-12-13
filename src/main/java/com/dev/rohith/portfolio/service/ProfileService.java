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

    private static final String NAME = "Rohith Kumar Karnati";
    private static final String ROLE = "Software Engineer";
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
                I'm Rohith Kumar Karnati, a backend-focused software engineer with 5+ years
                of experience building and scaling high-performance distributed systems —
                microservices that handle 1,500+ RPS and support 500+ downstream clients
                across three regions at <150 ms average latency.

                My focus is backend systems end-to-end: Java, Spring Boot, databases,
                distributed systems, OAuth2, mTLS, observability and cloud-native
                engineering, plus the Linux and deployment infrastructure that keeps
                production systems running under load.

                I hold a B.E. in Electronics & Communication Engineering and I'm currently
                a Software Engineer at Wissen Technology, working on Morgan Stanley's
                Datalink platform — a microservices data-abstraction layer serving 500+
                downstream clients at <150 ms average latency and distributing 50M+ rows
                per day.""";
    }

    /** Employment / deployment history, sourced from resume. */
    public List<ExperienceEntry> getExperience() {
        return List.of(
                new ExperienceEntry(
                        "PRODUCTION",
                        "Software Engineer",
                        "Morgan Stanley — FTC via Wissen Technology, Bengaluru",
                        "Feb 2024 — Present",
                        List.of(
                                "Extended an existing multi-layered microservices platform serving 500+ downstream clients across three regions (Tokyo, London and New York), sustaining 1,500+ RPS at <150 ms average latency.",
                                "Designed and built AuthService, extending OAuth2 from system-to-system client credentials to the Authorization Code flow so 20K+ human users could query calendar and trading-hours data securely.",
                                "Designed and built the Gateway service: an mTLS and cloud-IdP OAuth2 reach-back path that gets past firewall restrictions while staying portable and secure.",
                                "Built BulkService under the architect's guidance, replacing a blocking REST endpoint with a streaming service that handles 10,000+ identifiers per request, a 300%+ throughput improvement.",
                                "Built REST APIs for exact-match, cross-reference and criteria-based queries, routing each request to the right backing store across SingleStore, MSSQL, MongoDB and Sybase.",
                                "Replaced an Azure Spring Apps routing proxy (client cloud → our cloud → on-premises) by moving the reach-back logic into the client-side application, removing redundant cloud infrastructure.",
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
    public static final String PROJECT_CATEGORY_PRACTICE = "LLD Practice";
    public static final String PROJECT_CATEGORY_IN_PROGRESS = "In Progress";

    private static final String GITHUB_REPO = GITHUB_PROFILE_URL + "/";

    /**
     * Portfolio projects. Order matters: the dashboard renders Featured, then LLD Practice,
     * then In Progress, so unfinished work never sits at the top.
     */
    public List<ProjectEntry> getProjects() {
        return List.of(
                new ProjectEntry(
                        "This Portfolio: a Spring Boot Terminal",
                        PROJECT_CATEGORY_FEATURED,
                        "The backend behind this site: a server-rendered dashboard plus a Linux-style "
                                + "terminal whose every command runs on the server, with live metrics.",
                        "Wanted a personal site that shows backend engineering in the running system itself, "
                                + "not a templated frontend showcase.",
                        "Architecture: Thymeleaf renders the dashboard from one ProfileService, so the page, "
                                + "the terminal and the API never disagree. The terminal posts each command to "
                                + "/api/developer/terminal, where a CommandRegistry dispatches it to a "
                                + "TerminalCommand bean against an in-memory virtual filesystem. GitHub data comes "
                                + "through a reactive WebClient, cached in Caffeine so page loads never hit GitHub's "
                                + "rate limit. The `metrics` command reads request counts, p95 latency and uptime "
                                + "from Micrometer, and a startup warm-up keeps the first command fast.",
                        List.of("Java 21", "Spring Boot", "Actuator / Micrometer", "WebFlux", "Caffeine",
                                "Thymeleaf", "Docker"),
                        List.of(new ProjectEntry.Link("View on GitHub", GITHUB_REPO + "backend-portfolio")),
                        false
                ),
                new ProjectEntry(
                        "Low-Level Design Practice",
                        PROJECT_CATEGORY_PRACTICE,
                        "Three classic LLD exercises, built to practise object modelling and clean "
                                + "separation of concerns: BookMyShow, Parking Lot and Snake and Ladder.",
                        "Interview-style design problems: model a domain cleanly instead of reaching for "
                                + "ad-hoc CRUD logic.",
                        "BookMyShow models movies, shows, seats and payments as JPA entities on MySQL. Parking "
                                + "Lot uses data structures for fast vacant-spot lookup on a multi-level lot. Snake "
                                + "and Ladder is a CLI game with tests for rule adherence.",
                        List.of("Java", "Spring Boot", "Spring Data JPA", "MySQL", "OOP", "Design Patterns"),
                        List.of(
                                new ProjectEntry.Link("BookMyShow", GITHUB_REPO + "BookMyShow_Clone"),
                                new ProjectEntry.Link("Parking Lot", GITHUB_REPO + "ParkingLot"),
                                new ProjectEntry.Link("Snake and Ladder", GITHUB_REPO + "Snake-And-Ladder")
                        ),
                        false
                ),
                // TODO(Rohith): once the repo is public with a README, design note and measured benchmarks
                //               (redirect p50/p99, RPS), add the link, set placeholder to false and move it to Featured.
                new ProjectEntry(
                        "URL Shortener with Redis",
                        PROJECT_CATEGORY_IN_PROGRESS,
                        "A URL shortening service with Redis-backed redirects.",
                        "Redirects are read-heavy and latency-sensitive, so the lookup path should stay fast "
                                + "as traffic grows.",
                        "Spring Boot service using Redis for short-code lookups, with the full stack runnable "
                                + "locally via Docker Compose.",
                        List.of("Java 21", "Spring Boot", "Redis", "Docker Compose"),
                        List.of(),
                        true
                )
        );
    }

    /** Short write-ups. Status is PUBLISHED, or DRAFT for entries that are titled but not yet written. */
    public List<NoteEntry> getNotes() {
        return List.of(
                new NoteEntry(
                        "PUBLISHED",
                        "Engineering a blocking REST endpoint into a streaming bulk service",
                        "The original endpoint took one identifier per request. As downstream demand grew, "
                                + "it became a throughput ceiling. Load testing pinned the bottleneck on a "
                                + "blocking RestTemplate call that buffered very large responses in full before "
                                + "returning anything. I replaced it with a streaming bulk service that accepts "
                                + "10,000+ identifiers per request and streams results back as they're produced, "
                                + "rather than holding the whole payload in memory. The result was a 300%+ "
                                + "throughput improvement. The lesson: for large payloads, how you move the data "
                                + "matters as much as how fast you compute it."
                )
        );
    }

    /** Tech stack, grouped by category, sourced from resume. */
    public List<TechCategory> getTechStack() {
        return List.of(
                new TechCategory("Backend", List.of("Java", "Spring Boot", "Spring MVC", "Microservices", "JPA / Hibernate")),
                new TechCategory("APIs & Security", List.of("REST APIs", "OAuth2 / OIDC", "JWT", "mTLS")),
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
