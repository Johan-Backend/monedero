package com.johan.monedero.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Import(UserService.class)
public class UserServiceIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    UserService service;

    @Autowired
    UserRepository repository;

    @Autowired
    TestEntityManager em;

    @Test 
    void createUser_success(){
        service.createUser(" Pedro@Y.com ", "hash1");

        em.flush();
        em.clear(); 

        User save = repository.findByEmail("pedro@y.com").orElseThrow();

        assertThat(save.getPasswordHash()).isEqualTo("hash1");
        assertThat(save.getDateCreation()).isNotNull();
    }

    @Test
    void createUser_throwEmailAlreadyExist(){
        service.createUser(" Pedro@Y.com ", "hash1");
        em.flush();

        assertThatThrownBy(()-> service.createUser(" Pedro@Y.com ", "hash1")).isInstanceOf(EmailAlreadyRegisteredException.class);
    }
}