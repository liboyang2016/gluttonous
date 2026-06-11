package com.gluttonous.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(length = 120)
    private String passwordHash;

    @Column(length = 32)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LoginProvider loginProvider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole role = UserRole.CUSTOMER;

    @Column(unique = true, length = 128)
    private String wxOpenId;

    @Column(length = 128)
    private String unionId;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected User() {
    }

    public User(String username, String passwordHash, String phone, LoginProvider loginProvider, String wxOpenId, String unionId) {
        this(username, passwordHash, phone, loginProvider, UserRole.CUSTOMER, wxOpenId, unionId);
    }

    public User(String username, String passwordHash, String phone, LoginProvider loginProvider, UserRole role, String wxOpenId, String unionId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.loginProvider = loginProvider;
        this.role = role == null ? UserRole.CUSTOMER : role;
        this.wxOpenId = wxOpenId;
        this.unionId = unionId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhone() { return phone; }
    public LoginProvider getLoginProvider() { return loginProvider; }
    public UserRole getRole() { return role; }
    public String getWxOpenId() { return wxOpenId; }
    public String getUnionId() { return unionId; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void updateWeChatIdentity(String unionId) {
        if (unionId != null && !unionId.isBlank()) {
            this.unionId = unionId;
        }
    }
}
