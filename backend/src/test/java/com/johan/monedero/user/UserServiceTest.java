package com.johan.monedero.user;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
 
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock 
    UserRepository userRepository;

    @InjectMocks  
    UserService userService;

    @Test 
    void createUser_success(){
        when(userRepository.existsByEmail("pedro@y.com")).thenReturn(false);

        userService.createUser("  Pedro@Y.com ",  "hash123");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("pedro@y.com");
    }

    @Test 
    void createUser_throwEmailAlreadyExist(){
        when(userRepository.existsByEmail("pedro@y.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser("pedro@y.com", "hash123"))
            .isInstanceOf(EmailAlreadyRegisteredException.class);

        verify(userRepository, never()).saveAndFlush(any());
    }

    // it`s for the concurrence, when two request arrive the same time.
    @Test
    void createUser_EmailDuplicated_rethrowsEmailAlreadyExist(){
        var cve = new ConstraintViolationException(
            "Duplicate entry",                  
            new SQLException("Duplicate entry"),
            userService.UK_EMAIL); 

        when(userRepository.saveAndFlush(any(User.class))).thenThrow(new DataIntegrityViolationException("Duplicate entry", cve));

        assertThrows(EmailAlreadyRegisteredException.class, () -> userService.createUser("pedro@y.com", "hash123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"check_usuario_email_lower"})
    void createUser_otherConstraint_rethrowsOriginal(String ConstraintName){
        var originalException = new DataIntegrityViolationException("X", new ConstraintViolationException("x", new  SQLException("x"), ConstraintName));

        when(userRepository.saveAndFlush(any(User.class))).thenThrow(originalException);

        var ex = assertThrows(DataIntegrityViolationException.class, () -> userService.createUser("pedro@y.com", "hash123"));

        assertSame(originalException, ex);
    }
}