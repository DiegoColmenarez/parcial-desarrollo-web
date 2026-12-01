package com.jcaa.usersmanagement.infrastructure.security;

import io.javalin.security.RouteRole;

public enum AccessRole implements RouteRole {
    PUBLIC,
    ADMIN,
    REVIEWER,
    MEMBER
}