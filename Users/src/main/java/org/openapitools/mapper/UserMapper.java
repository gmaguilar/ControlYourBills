package org.openapitools.mapper;

import java.time.ZoneOffset;
import java.util.UUID;
import org.openapitools.entity.User;
import org.openapitools.entity.UserGroup;
import org.openapitools.model.LoginResponse;
import org.openapitools.model.MessageResponse;
import org.openapitools.model.QtyWastedResponse;
import org.openapitools.model.UserResponse;
import org.springframework.stereotype.Component;

/** Conversión manual entre las entidades y los DTO generados. */
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getEmail(),
                toDto(user.getGroup()),
                user.getCreationDate().atOffset(ZoneOffset.UTC),
                user.getBudget(),
                user.getQtyWasted());
    }

    public QtyWastedResponse toQtyWastedResponse(User user) {
        return new QtyWastedResponse(user.getId(), user.getQtyWasted());
    }

    /** El token es el id del usuario. */
    public LoginResponse toLoginResponse(UUID userId, String message) {
        return new LoginResponse(userId.toString(), LoginResponse.TokenTypeEnum.BEARER).message(message);
    }

    public MessageResponse toMessage(String message) {
        return new MessageResponse(message);
    }

    private org.openapitools.model.UserGroup toDto(UserGroup group) {
        return org.openapitools.model.UserGroup.valueOf(group.name());
    }
}
