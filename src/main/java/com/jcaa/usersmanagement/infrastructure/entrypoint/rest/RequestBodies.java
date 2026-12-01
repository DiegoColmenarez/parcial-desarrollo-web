package com.jcaa.usersmanagement.infrastructure.entrypoint.rest;

import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;

public final class RequestBodies {

    private static final String INVALID_BODY = "El cuerpo de la peticion no es un JSON valido.";

    private RequestBodies() {}

    public static <T> T read(final Context ctx, final Class<T> type) {
        final T body;
        try {
            body = ctx.bodyAsClass(type);
        } catch (final HttpResponseException exception) {
            throw exception;
        } catch (final Exception exception) {
            throw new BadRequestResponse(INVALID_BODY);
        }
        if (body == null) {
            throw new BadRequestResponse(INVALID_BODY);
        }
        return body;
    }
}