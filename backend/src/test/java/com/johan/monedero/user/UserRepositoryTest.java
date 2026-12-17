package com.johan.monedero.user;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
public class UserRepositoryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");
    
    @Autowired
    UserRepository userRepository;

    // This case is for violates check "check_usuario_email_lower"
    @Test
    void saveAndFlush_emailDuplicatedWithCapitalLetters_throwException(){
        userRepository.saveAndFlush(new User("pedro@y.com", "hash1"));

        assertThatThrownBy(()-> userRepository.saveAndFlush(new User("PEDRO@Y.com", "hash1"))).isInstanceOf(DataIntegrityViolationException.class);
    }

    // This case is for violates unique constraint "uk_users_email"
    @Test
    void saveAndFlush_emailDuplicated_throwException(){
        userRepository.saveAndFlush(new User("pedro@y.com", "hash1"));

        assertThatThrownBy(()-> userRepository.saveAndFlush(new User("PEDRO@Y.com", "hash1"))).isInstanceOf(DataIntegrityViolationException.class);
    }
}