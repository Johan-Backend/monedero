package com.johan.monedero.user;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "users")
public class User {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    
    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    protected User(){}

    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.dateCreation = Instant.now();
    }

    public long getId(){ return id;}
    public String getEmail(){ return email;}
    public String getPasswordHash(){ return passwordHash;}
    public Instant getDateCreation(){ return dateCreation;}
}