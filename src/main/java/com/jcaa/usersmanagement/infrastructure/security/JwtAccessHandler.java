package com.jcaa.usersmanagement.infrastructure.security;

import com.jcaa.usersmanagement.domain.exception.DomainException;
import io.javalin.http.Context;
import io.javalin.http.ForbiddenResponse;
import io.javalin.http.Handler;
import io.javalin.http.UnauthorizedResponse;
import io.javalin.security.RouteRole;
import io.jsonwebtoken.JwtException;
import java.util.Optional;
import java.util.Set;

public final class JwtAccessHandler implements Handler {

    public static final String ATTR_ROLE = "authenticatedRole";
    public static final String ATTR_USER_ID = "authenticatedUserId";

    private static final Set<String> PUBLIC_PATHS = Set.of("/swagger-ui.html", "/openapi.json");

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String UNAUTHORIZED_MESSAGE = "Autenticacion requerida o token invalido.";
    private static final String FORBIDDEN_MESSAGE = "No tiene permisos para realizar esta operacion.";

    private final JwtTokenService jwtTokenService;

    public JwtAccessHandler(final JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public void handle(final Context ctx) {
        if (PUBLIC_PATHS.contains(ctx.path())) {
            return;
        }
        final Optional<JwtPrincipal> principal = readPrincipal(ctx);
        principal.ifPresent(
                p -> {
                    ctx.attribute(ATTR_ROLE, AccessRole.valueOf(p.role().name()));
                    ctx.attribute(ATTR_USER_ID, p.userId());
                });

        final Set<RouteRole> allowedRoles = ctx.routeRoles();
        if (allowedRoles.contains(AccessRole.PUBLIC)) {
            return;
        }
        if (principal.isEmpty()) {
            throw new UnauthorizedResponse(UNAUTHORIZED_MESSAGE);
        }
        final AccessRole caller = AccessRole.valueOf(principal.get().role().name());
        if (!allowedRoles.isEmpty() && !allowedRoles.contains(caller)) {
            throw new ForbiddenResponse(FORBIDDEN_MESSAGE);
        }
    }

    private Optional<JwtPrincipal> readPrincipal(final Context ctx) {
        final String authorization = ctx.header(AUTHORIZATION_HEADER);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return Optional.empty();
        }
        final String token = authorization.substring(BEARER_PREFIX.length()).trim();
        try {
            return Optional.of(jwtTokenService.parse(token));
        } catch (final JwtException | DomainException | IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }
}