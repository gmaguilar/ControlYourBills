package org.openapitools.repository;

import org.openapitools.entity.User;

public interface UserWriter {

    User insert(User user);

    User update(User user);
}
