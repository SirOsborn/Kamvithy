package com.kamvithy.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConditionalOnMissingBean(DataSource.class)
    public DataSource dataSource(Environment env) {
        // Prefer explicit Spring properties if provided
        String springUrl = env.getProperty("spring.datasource.url");
        String springUser = env.getProperty("spring.datasource.username");
        String springPass = env.getProperty("spring.datasource.password");
        if (springUrl != null && !springUrl.isBlank()) {
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(springUrl);
            if (springUser != null) cfg.setUsername(springUser);
            if (springPass != null) cfg.setPassword(springPass);
            return new HikariDataSource(cfg);
        }

        // Fallbacks for common cloud providers
        String jdbcUrl = env.getProperty("JDBC_DATABASE_URL");
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            String databaseUrl = env.getProperty("DATABASE_URL"); // e.g., postgres://user:pass@host:5432/db
            if (databaseUrl != null && !databaseUrl.isBlank()) {
                jdbcUrl = toJdbcUrl(databaseUrl);
            }
        }

        if (jdbcUrl != null && !jdbcUrl.isBlank()) {
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(jdbcUrl);
            // If USER/PASSWORD are not embedded in URL, use env fallbacks
            String user = env.getProperty("SPRING_DATASOURCE_USERNAME", env.getProperty("DB_USERNAME"));
            String pass = env.getProperty("SPRING_DATASOURCE_PASSWORD", env.getProperty("DB_PASSWORD"));
            if (user != null) cfg.setUsername(user);
            if (pass != null) cfg.setPassword(pass);
            return new HikariDataSource(cfg);
        }

        // As a last resort, return a DataSource that will fail fast with a clear message
        throw new IllegalStateException("No datasource configuration found. Set SPRING_DATASOURCE_URL or JDBC_DATABASE_URL or DATABASE_URL.");
    }

    private static String toJdbcUrl(String url) {
        try {
            // Accept both postgres:// and postgresql://
            String normalized = url.replaceFirst("^postgres(ql)?://", "postgresql://");
            URI uri = new URI(normalized);
            String scheme = uri.getScheme();
            if (!Objects.equals(scheme, "postgresql")) return url; // unknown scheme, return as-is
            String userInfo = uri.getUserInfo();
            String creds = userInfo != null ? userInfo + "@" : "";
            String host = uri.getHost();
            int port = uri.getPort();
            String path = uri.getPath();
            String query = uri.getQuery();
            StringBuilder jdbc = new StringBuilder("jdbc:postgresql://");
            jdbc.append(host);
            if (port > 0) jdbc.append(":").append(port);
            if (path != null) jdbc.append(path);
            if (query != null && !query.isBlank()) jdbc.append("?").append(query);
            // Note: username/password, if present, are embedded in userInfo and will be parsed by driver if included in URL params.
            // Many providers embed creds in the URL; the PostgreSQL JDBC driver can parse them from the URL query as user/password.
            // However, if they are only in userinfo, driver ignores them, so we prefer setting username/password via Hikari where possible.
            return jdbc.toString();
        } catch (URISyntaxException e) {
            return url;
        }
    }
}
