package org.openapitools.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Locale;
import java.util.UUID;
import org.openapitools.entity.User;
import org.openapitools.exception.EmailAlreadyRegisteredException;
import org.openapitools.exception.ForbiddenException;
import org.openapitools.exception.InvalidCredentialsException;
import org.openapitools.exception.InvalidDataException;
import org.openapitools.exception.UserNotFoundException;
import org.openapitools.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    static final int MAX_NAME_LENGTH = 100;
    static final int MAX_EMAIL_LENGTH = 254;
    static final int MIN_PASSWORD_LENGTH = 8;
    static final int MAX_PASSWORD_BYTES = 72; // límite de BCrypt
    static final String INVALID_CREDENTIALS = "Invalid credentials.";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AmountValidator amounts;
    private final Clock clock;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder, AmountValidator amounts, Clock clock) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.amounts = amounts;
        this.clock = clock;
    }

    /** Registro: email único (sin distinguir mayúsculas), hash BCrypt, grupo USER y totales a cero. */
    @Transactional
    public User register(String name, String surname, String email, String rawPassword) {
        String cleanName = requireText(name, "name", MAX_NAME_LENGTH);
        String cleanSurname = requireText(surname, "surname", MAX_NAME_LENGTH);
        String cleanEmail = normalizeEmail(email);
        requirePassword(rawPassword);
        if (users.existsByEmail(cleanEmail)) {
            throw new EmailAlreadyRegisteredException("The email is already registered.");
        }
        User user = User.register(UUID.randomUUID(), cleanName, cleanSurname, cleanEmail,
                passwordEncoder.encode(rawPassword), clock.instant());
        return users.insert(user);
    }

    /** Devuelve el id del usuario, que es su token. Email inexistente y contraseña incorrecta dan el mismo error. */
    @Transactional(readOnly = true)
    public UUID login(String email, String rawPassword) {
        String cleanEmail = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        return users.findByEmail(cleanEmail)
                .filter(user -> rawPassword != null && passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                .map(User::getId)
                .orElseThrow(() -> new InvalidCredentialsException(INVALID_CREDENTIALS));
    }

    @Transactional(readOnly = true)
    public User getProfile(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found."));
    }

    /**
     * Reemplaza el total gastado por el valor recibido; repetir la llamada no cambia el resultado.
     * Solo el propio usuario (Bills reenvía su token) puede cambiar su total.
     */
    @Transactional
    public User replaceQtyWasted(UUID requesterId, UUID userId, BigDecimal qtyWasted) {
        if (!userId.equals(requesterId)) {
            throw new ForbiddenException("Forbidden.");
        }
        BigDecimal value = amounts.requireNonNegative(qtyWasted, "qtyWasted");
        User user = getProfile(userId);
        return users.update(user.withQtyWasted(value));
    }

    public static String normalizeEmail(String email) {
        String clean = requireText(email, "email", MAX_EMAIL_LENGTH).toLowerCase(Locale.ROOT);
        int at = clean.indexOf('@');
        if (at < 1 || at != clean.lastIndexOf('@') || at == clean.length() - 1 || clean.contains(" ")) {
            throw new InvalidDataException("email: must be a well-formed email address.");
        }
        return clean;
    }

    private static String requireText(String value, String field, int maxLength) {
        String clean = value == null ? "" : value.strip();
        if (clean.isEmpty()) {
            throw new InvalidDataException(field + " must not be blank.");
        }
        if (clean.length() > maxLength) {
            throw new InvalidDataException(field + " must have at most " + maxLength + " characters.");
        }
        return clean;
    }

    private static void requirePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidDataException("password must have at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new InvalidDataException("password must not exceed " + MAX_PASSWORD_BYTES + " bytes.");
        }
    }
}
