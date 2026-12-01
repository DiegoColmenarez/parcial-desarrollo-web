package com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller;

import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.response.HealthRestResponse;
import com.jcaa.usersmanagement.infrastructure.security.AccessRole;
import io.javalin.Javalin;

public final class HealthRestController {

    private static final String NAME = "users-management";
    private static final String VERSION = "3.0.0";

    public void register(final Javalin app) {
        app.get("/health", ctx -> ctx.json(new HealthRestResponse("UP", NAME, VERSION)), AccessRole.PUBLIC);
    }
}