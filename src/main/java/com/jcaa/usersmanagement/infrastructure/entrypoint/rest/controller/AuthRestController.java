package com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller;

import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.service.dto.command.LoginCommand;
import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.RequestBodies;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.request.LoginRestRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.response.LoginRestResponse;
import com.jcaa.usersmanagement.infrastructure.security.AccessRole;
import com.jcaa.usersmanagement.infrastructure.security.JwtTokenService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class AuthRestController {

    private static final String BEARER_TOKEN_TYPE = "Bearer";

    private final LoginUseCase loginUseCase;
    private final JwtTokenService jwtTokenService;

    public void register(final Javalin app) {
        app.post("/api/auth/login", this::login, AccessRole.PUBLIC);
    }

    private void login(final Context ctx) {
        final LoginRestRequest request = RequestBodies.read(ctx, LoginRestRequest.class);
        final UserModel user = loginUseCase.execute(new LoginCommand(request.email(), request.password()));
        ctx.json(
                new LoginRestResponse(
                        jwtTokenService.generate(user), BEARER_TOKEN_TYPE, jwtTokenService.expirationSeconds()));
    }
}