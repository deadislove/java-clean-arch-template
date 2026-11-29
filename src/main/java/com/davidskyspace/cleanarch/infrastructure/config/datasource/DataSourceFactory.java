package com.davidskyspace.cleanarch.infrastructure.config.datasource;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Explicit Factory Pattern for DataSource selection, mirroring the NestJS
 * template's DB_TYPE-driven factory. Spring's idiomatic approach would just
 * rely on spring.datasource.* autoconfiguration per profile, but this keeps
 * the "swap the DB without touching business code" story explicit.
 *
 * Active profile (spring.profiles.active=h2|postgres|mysql) selects exactly
 * one @Bean below; defining it ourselves disables Spring Boot's
 * DataSourceAutoConfiguration for that profile.
 */
@Configuration
public class DataSourceFactory {

    @Bean
    @Profile("h2")
    public DataSource h2DataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username:sa}") String username,
            @Value("${spring.datasource.password:}") String password) {
        return DataSourceBuilder.create()
                .driverClassName("org.h2.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();
    }

    @Bean
    @Profile("postgres")
    public DataSource postgresDataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password) {
        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();
    }

    @Bean
    @Profile("mysql")
    public DataSource mysqlDataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password) {
        return DataSourceBuilder.create()
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();
    }
}
