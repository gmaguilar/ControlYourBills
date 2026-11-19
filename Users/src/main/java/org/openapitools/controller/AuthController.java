package org.openapitools.controller;

import org.openapitools.api.AuthApi;
import org.openapitools.mapper.UserMapper;
import org.openapitools.model.LoginRequest;
import org.openapitools.model.LoginResponse;
import org.openapitools.model.MessageResponse;
import org.openapitools.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** Controlador de /auth. El token es el id del usuario . */
@RestController
public class AuthController implements AuthApi {

    private final UserService userService;
    private final UserMapper mapper;

    public AuthController(UserService userService, UserMapper mapper) {
        this.userService = userService;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<LoginResponse> login(LoginRequest request) {
        return ResponseEntity.ok(mapper.toLoginResponse(
                userService.login(request.getEmail(), request.getPassword()), "Login successful."));
    }

    @Override
    public ResponseEntity<MessageResponse> logout() {
        return ResponseEntity.ok(mapper.toMessage("Session closed successfully."));
    }
}
