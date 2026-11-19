package org.openapitools.repository;

import java.util.Optional;
import java.util.UUID;
import org.openapitools.entity.User;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, UUID>, UserWriter {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
