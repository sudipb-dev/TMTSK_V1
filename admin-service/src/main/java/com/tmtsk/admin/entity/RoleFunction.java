package com.tmtsk.admin.entity;

import jakarta.persistence.*;

/**
 * Role Function Mapping Entity
 */
@Entity
@Table(name = "role_functions")
public class RoleFunction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "function_id", nullable = false)
    private Function function;

    @Column(nullable = false)
    private Boolean isActive = true;

    public RoleFunction() {
    }

    public RoleFunction(Long id, Role role, Function function, Boolean isActive) {
        this.id = id;
        this.role = role;
        this.function = function;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Function getFunction() {
        return function;
    }

    public void setFunction(Function function) {
        this.function = function;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}