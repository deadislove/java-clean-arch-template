package com.davidskyspace.cleanarch.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.davidskyspace.cleanarch.domain.entity.Product;

/**
 * Real-Postgres integration test exercising the "postgres" profile end to
 * end, including DataSourceFactory's postgresDataSource @Bean. Tagged
 * "integration" and excluded from the default `mvn test` run (see
 * maven-surefire-plugin's excludedGroups in pom.xml) because it needs a
 * Docker daemon. Run explicitly with: mvn test -Dgroups=integration
 */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class ProductRepositoryAdapterIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void registerDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ProductRepositoryAdapter productRepositoryAdapter;

    @Test
    void createsAndFindsProductAgainstRealPostgres() {
        Product saved = productRepositoryAdapter.createProduct(
                Product.builder().name("Gadget").description("A gadget").price(new BigDecimal("19.99")).build())
                .getValue();

        var found = productRepositoryAdapter.findProductById(saved.getId());

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isPresent();
        assertThat(found.getValue().get().getName()).isEqualTo("Gadget");
    }
}
