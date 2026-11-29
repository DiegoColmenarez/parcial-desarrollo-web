package com.jcaa.usersmanagement.infrastructure.security;

public record JwtProperties(String secret, long expirationSeconds) {}
