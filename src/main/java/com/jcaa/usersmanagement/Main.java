package com.jcaa.usersmanagement;

import com.jcaa.usersmanagement.application.service.CreateComputerService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteComputerService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.GetAllComputersService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetComputerByIdService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.UpdateComputerService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ComputerRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DataSourceFactory;
import com.jcaa.usersmanagement.infrastructure.config.Env;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.advice.ExceptionHandlers;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller.AuthRestController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller.ComputerRestController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller.HealthRestController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.rest.controller.UserRestController;
import com.jcaa.usersmanagement.infrastructure.security.JwtAccessHandler;
import com.jcaa.usersmanagement.infrastructure.security.JwtProperties;
import com.jcaa.usersmanagement.infrastructure.security.JwtTokenService;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import javax.sql.DataSource;

public final class Main {

    private static final String DEFAULT_PORT = "8080";
    private static final String DEFAULT_JWT_EXPIRATION_SECONDS = "900";

    private Main() {}

    public static void main(final String[] args) {
        final DataSource dataSource = DataSourceFactory.fromEnv();
        final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        final JwtTokenService jwtTokenService =
                new JwtTokenService(
                        new JwtProperties(
                                Env.required("JWT_SECRET"),
                                Long.parseLong(
                                        Env.optional("JWT_EXPIRATION_SECONDS", DEFAULT_JWT_EXPIRATION_SECONDS))));

        final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(dataSource);
        final ComputerRepositoryMySQL computerRepository = new ComputerRepositoryMySQL(dataSource);

        final LoginService loginService = new LoginService(userRepository, validator);
        final CreateUserService createUser = new CreateUserService(userRepository, userRepository, validator);
        final UpdateUserService updateUser =
                new UpdateUserService(userRepository, userRepository, userRepository, validator);
        final DeleteUserService deleteUser = new DeleteUserService(userRepository, userRepository, validator);
        final GetUserByIdService getUserById = new GetUserByIdService(userRepository, validator);
        final GetAllUsersService getAllUsers = new GetAllUsersService(userRepository);

        final CreateComputerService createComputer = new CreateComputerService(computerRepository, validator);
        final UpdateComputerService updateComputer =
                new UpdateComputerService(computerRepository, computerRepository, validator);
        final DeleteComputerService deleteComputer =
                new DeleteComputerService(computerRepository, computerRepository, validator);
        final GetComputerByIdService getComputerById = new GetComputerByIdService(computerRepository, validator);
        final GetAllComputersService getAllComputers = new GetAllComputersService(computerRepository);

        final Javalin app =
                Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));

        app.beforeMatched(new JwtAccessHandler(jwtTokenService));
        ExceptionHandlers.register(app);

        new HealthRestController().register(app);
        new AuthRestController(loginService, jwtTokenService).register(app);
        new UserRestController(createUser, updateUser, deleteUser, getUserById, getAllUsers).register(app);
        new ComputerRestController(createComputer, updateComputer, deleteComputer, getComputerById, getAllComputers)
                .register(app);

        app.start(Integer.parseInt(Env.optional("PORT", DEFAULT_PORT)));
    }
}