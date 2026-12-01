package com.jcaa.usersmanagement.infrastructure.entrypoint.rest.advice;

import com.jcaa.usersmanagement.domain.exception.ComputerNotFoundException;
import com.jcaa.usersmanagement.domain.exception.DomainException;
import com.jcaa.usersmanagement.domain.exception.InvalidCredentialsException;
import com.jcaa.usersmanagement.domain.exception.UserAlreadyExistsException;
import com.jcaa.usersmanagement.domain.exception.UserNotFoundException;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.response.ApiErrorResponse;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ExceptionHandlers {

    private static final Logger LOG = LoggerFactory.getLogger(ExceptionHandlers.class);
    private static final int BAD_REQUEST = 400;
    private static final int UNAUTHORIZED = 401;
    private static final int NOT_FOUND = 404;
    private static final int CONFLICT = 409;
    private static final int INTERNAL_ERROR = 500;

    private ExceptionHandlers() {}

    public static void register(final Javalin app) {
        app.exception(UserNotFoundException.class, (e, ctx) -> error(ctx, NOT_FOUND, e.getMessage()));
        app.exception(ComputerNotFoundException.class, (e, ctx) -> error(ctx, NOT_FOUND, e.getMessage()));
        app.exception(UserAlreadyExistsException.class, (e, ctx) -> error(ctx, CONFLICT, e.getMessage()));
        app.exception(InvalidCredentialsException.class, (e, ctx) -> error(ctx, UNAUTHORIZED, e.getMessage()));
        app.exception(DomainException.class, (e, ctx) -> error(ctx, BAD_REQUEST, e.getMessage()));
        app.exception(
                ConstraintViolationException.class,
                (e, ctx) ->
                        error(
                                ctx,
                                BAD_REQUEST,
                                e.getConstraintViolations().stream()
                                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                                        .collect(Collectors.joining(", "))));
        app.exception(HttpResponseException.class, (e, ctx) -> error(ctx, e.getStatus(), e.getMessage()));
        app.exception(
                PersistenceException.class,
                (e, ctx) -> {
                    LOG.error("Error de persistencia", e);
                    error(ctx, INTERNAL_ERROR, "Error de persistencia.");
                });
        app.exception(
                Exception.class,
                (e, ctx) -> {
                    LOG.error("Error interno", e);
                    error(ctx, INTERNAL_ERROR, "Error interno del servidor.");
                });
    }

    private static void error(final Context ctx, final int status, final String message) {
        ctx.status(status).json(new ApiErrorResponse(status, message));
    }
}