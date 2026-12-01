package com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller;

import com.jcaa.usersmanagement.application.port.in.CreateComputerUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteComputerUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllComputersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetComputerByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateComputerUseCase;
import com.jcaa.usersmanagement.domain.valueobject.ComputerId;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.RequestBodies;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.request.ComputerRestRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.mapper.ComputerRestMapper;
import com.jcaa.usersmanagement.infrastructure.security.AccessRole;
import io.javalin.Javalin;
import io.javalin.http.Context;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ComputerRestController {

    private static final String COMPUTERS_PATH = "/api/computers";
    private static final String COMPUTER_PATH = "/api/computers/{id}";
    private static final int CREATED = 201;
    private static final int NO_CONTENT = 204;

    private final CreateComputerUseCase createComputerUseCase;
    private final UpdateComputerUseCase updateComputerUseCase;
    private final DeleteComputerUseCase deleteComputerUseCase;
    private final GetComputerByIdUseCase getComputerByIdUseCase;
    private final GetAllComputersUseCase getAllComputersUseCase;

    public void register(final Javalin app) {
        app.get(COMPUTERS_PATH, this::getAll, AccessRole.ADMIN, AccessRole.REVIEWER);
        app.get(COMPUTER_PATH, this::getById, AccessRole.ADMIN, AccessRole.REVIEWER);
        app.post(COMPUTERS_PATH, this::create, AccessRole.ADMIN);
        app.put(COMPUTER_PATH, this::update, AccessRole.ADMIN);
        app.delete(COMPUTER_PATH, this::delete, AccessRole.ADMIN);
    }

    private void create(final Context ctx) {
        final ComputerRestRequest request = RequestBodies.read(ctx, ComputerRestRequest.class);
        final ComputerId id = createComputerUseCase.execute(ComputerRestMapper.toCreateCommand(request));
        ctx.status(CREATED).json(ComputerRestMapper.toIdResponse(id));
    }

    private void getAll(final Context ctx) {
        ctx.json(ComputerRestMapper.toResponseList(getAllComputersUseCase.execute()));
    }

    private void getById(final Context ctx) {
        ctx.json(
                ComputerRestMapper.toResponse(
                        getComputerByIdUseCase.execute(ComputerRestMapper.toGetByIdQuery(ctx.pathParam("id")))));
    }

    private void update(final Context ctx) {
        final ComputerRestRequest request = RequestBodies.read(ctx, ComputerRestRequest.class);
        updateComputerUseCase.execute(ComputerRestMapper.toUpdateCommand(ctx.pathParam("id"), request));
        ctx.status(NO_CONTENT);
    }

    private void delete(final Context ctx) {
        deleteComputerUseCase.execute(ComputerRestMapper.toDeleteCommand(ctx.pathParam("id")));
        ctx.status(NO_CONTENT);
    }
}
