package com.sample;

public record User(
    long id,
    String name,
    String email,
    String role,
    boolean isActive
) {}
