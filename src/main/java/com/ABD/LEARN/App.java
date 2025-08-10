package com.ABD.LEARN;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Adobe India Hackathon 2025 - Challenge 1a
 * Pure Java PDF Processing Solution
 *
 * Main Spring Boot application class
 */
@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties
public class App {

    public static void main(String[] args) {
        // Set system properties for optimal PDF processing
        System.setProperty("sun.java2d.cmm", "sun.java2d.cmm.kcms.KcmsServiceProvider");
        System.setProperty("java.awt.headless", "true");

        // Performance optimizations
        System.setProperty("java.util.concurrent.ForkJoinPool.common.parallelism", "8");

        SpringApplication app = new SpringApplication(App.class);

        // Set additional properties
        app.setAdditionalProfiles("adobe-challenge");

        app.run(args);
    }

    /**
     * CORS configuration for Adobe Express Add-on integration
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(
                                "https://new.express.adobe.com",
                                "https://express.adobe.com",
                                "http://localhost:3000",
                                "http://localhost:8080"
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }
}
