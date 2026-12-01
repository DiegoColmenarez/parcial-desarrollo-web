package com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.domain.enums.UserRole;
import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.RequestBodies;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.request.CreateUserRestRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.dto.request.UpdateUserRestRequest;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.mapper.UserRestMapper;
import com.jcaa.usersmanagement.infrastructure.security.AccessRole;
import com.jcaa.usersmanagement.infrastructure.security.JwtAccessHandler;
import io.javalin.Javalin;
import io.javalin.http.Context;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserRestController {

    private static final String USERS_PATH = "/api/users";
    private static final String USER_PATH = "/api/users/{id}";
    private static final int CREATED = 201;
    private static final int NO_CONTENT = 204;

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final GetAllUsersUseCase getAllUsersUseCase;

    public void register(final Javalin app) {
        app.post(USERS_PATH, this::create, AccessRole.PUBLIC);
        app.get(USERS_PATH, this::getAll, AccessRole.ADMIN, AccessRole.REVIEWER);
        app.get(USER_PATH, this::getById, AccessRole.ADMIN, AccessRole.REVIEWER);
        app.put(USER_PATH, this::update, AccessRole.ADMIN);
        app.delete(USER_PATH, this::delete, AccessRole.ADMIN);
    }

    private void create(final Context ctx) {
        final CreateUserRestRequest request = RequestBodies.read(ctx, CreateUserRestRequest.class);
        final AccessRole caller = ctx.attribute(JwtAccessHandler.ATTR_ROLE);
        final String role = caller == AccessRole.ADMIN ? request.role() : UserRole.MEMBER.name();
        final CreateUserRestRequest safeRequest =
                new CreateUserRestRequest(request.id(), request.name(), request.email(), request.password(), role);

        final UserModel user = createUserUseCase.execute(UserRestMapper.toCreateCommand(safeRequest));
        ctx.status(CREATED).json(UserRestMapper.toResponse(user));
    }

    private void getAll(final Context ctx) {
        ctx.json(UserRestMapper.toResponseList(getAllUsersUseCase.execute()));
    }

    private void getById(final Context ctx) {
        final UserModel user = getUserByIdUseCase.execute(UserRestMapper.toGetByIdQuery(ctx.pathParam("id")));
        ctx.json(UserRestMapper.toResponse(user));
    }

    private void update(final Context ctx) {
        final UpdateUserRestRequest request = RequestBodies.read(ctx, UpdateUserRestRequest.class);
        final UserModel user =
                updateUserUseCase.execute(UserRestMapper.toUpdateCommand(ctx.pathParam("id"), request));
        ctx.json(UserRestMapper.toResponse(user));
    }

    private void delete(final Context ctx) {
        deleteUserUseCase.execute(UserRestMapper.toDeleteCommand(ctx.pathParam("id")));
        ctx.status(NO_CONTENT);
    }
}