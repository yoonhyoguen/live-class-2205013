package com.ync.live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("app")
public record AppProperties(String publicUrl, List<String> bannedWords, int retentionDays, Instructor instructor) {

    public record Instructor(String email, String password) {
    }
}
