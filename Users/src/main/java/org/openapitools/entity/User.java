package org.openapitools.entity;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Table("users")
public class User {

    @Id
    private final UUID id;
    private final String name;
    private final String surname;
    private final String email;
    private final String passwordHash;
    @Column("user_group")
    private final UserGroup group;
    private final Instant creationDate;
    private final BigDecimal qtyWasted;
    private final BigDecimal budget;
    @Version
    private final Long version;

    @PersistenceCreator
    public User (UUID id, String name, String surname, String email, String passwordHash, UserGroup group, Instant creationDate, BigDecimal budget, BigDecimal qtyWasted, Long version) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.passwordHash = passwordHash;
        this.group = group;
        this.creationDate = creationDate;
        this.budget = budget;
        this.qtyWasted = qtyWasted;
        this.version = version;
    }

    /**
     * Description: User creation
     * Input: id, name, surname, email, password and creationDate
     * Outpunt: New user
     */
    public static User register(UUID id, String name, String surname, String email, String passwordHash, Instant now) {
        return new User(id, name, surname, email, passwordHash, UserGroup.USER, now, BigDecimal.ZERO.setScale(2), BigDecimal.ZERO.setScale(2), null);
    }

    /**
     * Description: Replace the qtyWasted
     * Input: newQtyWasted
     * Output: user edited
     */
    public User withQtyWasted(BigDecimal newQtyWasted) {
        return new User(id, name, surname, email, passwordHash, group, creationDate, budget, newQtyWasted, version);
    }
    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserGroup getGroup() {
        return group;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public BigDecimal getQtyWasted() {
        return qtyWasted;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public Long getVersion() {
        return version;
    }

}
