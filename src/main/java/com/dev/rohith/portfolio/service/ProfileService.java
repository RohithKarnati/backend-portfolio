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
                globally, with sub-150ms latency requirements.

                My focus is backend systems end-to-end: Java, Spring Boot, databases,
                distributed systems, OAuth2, mTLS, observability and cloud-native
                engineering, plus the Linux and deployment infrastructure that keeps
                production systems running under load.

                I hold a B.E. in Electronics & Communication Engineering and I'm currently
                a Senior Backend Engineer working on Morgan Stanley's Datalink platform —
                a microservices data-abstraction layer serving 500+ downstream users with
                a sub-150ms SLA.""";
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
                                "Designed a multi-layered microservices architecture serving 500+ downstream users across Tokyo, London and New York with a sub-150ms SLA.",
                                "Re-engineered a blocking REST endpoint into a streaming BulkService handling 10,000+ identifiers per request, delivering a 300%+ throughput improvement.",
                                "Extended OAuth2 authentication from client-credentials to Authorization Code Flow, enabling ~20k+ human users to securely query calendar and trading-hours data.",
                                "Managed 200+ production Linux hosts (160GB RAM / 16 vCPU each) supporting 1,500+ RPS, alongside end-to-end CI/CD via Docker and Jenkins across three global regions.",
                                "Shipped 20+ zero-rollback production releases supporting 50M+ daily data distributions with zero data-loss incidents.",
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
                                "Built a Documentation workflow tab guiding users through Credit and Approval stages of loan applications.",
                                "Developed RESTful CRUD endpoints for employee and customer records with Spring MVC and stored procedures.",
                                "Applied SOLID principles and Java design patterns (Singleton, Factory, Builder) to improve maintainability.",
                                "Participated in Agile/Scrum ceremonies, including a stint as Scrum Master for story refinement and planning."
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
    public static final String PROJECT_CATEGORY_FUNDAMENTALS = "LLD / Fundamentals";

    /** Portfolio projects, sourced from resume + this repository itself. */
    public List<ProjectEntry> getProjects() {
        return List.of(
                new ProjectEntry(
                        "Backend Portfolio Platform",
                        PROJECT_CATEGORY_FEATURED,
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
                )
        );
    }

    /** Longer-form write-ups. DRAFT entries are titled but not yet written. */
    public List<NoteEntry> getNotes() {
        return List.of(
                new NoteEntry(
                        "DRAFT",
                        "Re-engineering a blocking REST endpoint into a streaming BulkService",
                        "A synchronous, one-identifier-per-request endpoint became a throughput "
                                + "ceiling as downstream demand grew. This walks through re-architecting "
                                + "it into a streaming BulkService that batches 10,000+ identifiers per "
                                + "request, the backpressure and memory tradeoffs that came with it, and "
                                + "how it delivered a 300%+ throughput improvement without breaking "
                                + "existing consumers. Full write-up coming soon."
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
