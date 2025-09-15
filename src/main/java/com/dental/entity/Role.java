package com.dental.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private RoleName name;

    public Role() {}

    public Role(RoleName name) {
        this.name = name;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public RoleName getName() { return name; }
    public void setName(RoleName name) { this.name = name; }

    public enum RoleName {
        ROLE_PATIENT,
        ROLE_DENTIST,
        ROLE_ADMIN,
        ROLE_RECEPTIONIST,
        ROLE_BILLING_ASSISTANT,
        ROLE_INVENTORY_MANAGER
    }
}
