package org.openapitools.controller;

import java.net.URI;
import java.util.UUID;
import org.openapitools.api.UsersApi;
import org.openapitools.entity.User;
import org.openapitools.mapper.UserMapper;
import org.openapitools.model.CreateUserRequest;
import org.openapitools.model.QtyWastedResponse;
import org.openapitools.model.UpdateQtyWasted;
import org.openapitools.model.UserResponse;
import org.openapitools.security.AuthenticatedUser;
import org.openapitools.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador de /users. Solo convierte y delega; las operaciones fuera del MVP conservan
 * el método por defecto de la interfaz generada (501).
 */
@RestController
public class UsersController implements UsersApi {

    private final UserService userService;
    private final UserMapper mapper;
    private final AuthenticatedUser authenticatedUser;

    public UsersController(UserService userService, UserMapper mapper, AuthenticatedUser authenticatedUser) {
        this.userService = userService;
        this.mapper = mapper;
        this.authenticatedUser = authenticatedUser;
    }

    @Override
    public ResponseEntity<UserResponse> createUser(CreateUserRequest request) {
        User user = userService.register(request.getName(), request.getSurname(), request.getEmail(),
                request.getPassword());
        return ResponseEntity.created(URI.create("/users/" + user.getId())).body(mapper.toResponse(user));
    }

    @Override
    public ResponseEntity<UserResponse> getUserProfile() {
        return ResponseEntity.ok(mapper.toResponse(userService.getProfile(authenticatedUser.id())));
    }

    @Override
    public ResponseEntity<QtyWastedResponse> updateUserQtyWasted(UUID userId, UpdateQtyWasted request) {
        User user = userService.replaceQtyWasted(authenticatedUser.id(), userId, request.getQtyWasted());
        return ResponseEntity.ok(mapper.toQtyWastedResponse(user));
    }
}
