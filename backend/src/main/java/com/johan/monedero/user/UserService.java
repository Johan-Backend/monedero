package com.johan.monedero.user;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service 
public class UserService{ 
    private final UserRepository repository;
    // Define in V4__unique_constraint_email
    final String UK_EMAIL = "uk_users_email";

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional 
    public void createUser(String email, String hashPassword){
        String normalizedEmail = email.trim().toLowerCase();

        if(repository.existsByEmail(normalizedEmail)){
            throw new EmailAlreadyRegisteredException();
        }

        User newUser = new User(normalizedEmail, hashPassword);

        try {
            repository.saveAndFlush(newUser);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException cve && UK_EMAIL.equalsIgnoreCase(cve.getConstraintName())) {
                throw new EmailAlreadyRegisteredException();
            }

            throw e;
        }
    }
} 