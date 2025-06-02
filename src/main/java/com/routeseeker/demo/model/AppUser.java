package com.routeseeker.demo.model;


import jakarta.persistence.*;

/**
 * Model for User
 */
@Entity
@Table(name = "users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // username column
    @Column(nullable = false, unique = true)
    private String username;

    // password column (bcrypt)
    @Column(nullable = false)
    private String password;

    @Column(nullable = true)
    private String roles; // ex: "ROLE_ADMIN,ROLE_USER"


    public AppUser() {}

    public AppUser(String username, String password, String roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }
}

