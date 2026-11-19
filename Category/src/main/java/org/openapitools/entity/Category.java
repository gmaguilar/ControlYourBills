package org.openapitools.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Table("category")
public class Category {
    @Id
    private final UUID id;
    private final UUID userId;
    private final String name;
    private final String nameNormalized;
    private final String description;
    private final Instant createdAt;
    @Column("is_active")
    private final boolean active;
    private final UUID parentId;
    @Version
    private final Long version;

    public Category(UUID id, UUID userId, String name, String nameNormalized, String description, Instant createdAt, boolean active, UUID parentId, Long version) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.nameNormalized = nameNormalized;
        this.description = description;
        this.createdAt = createdAt;
        this.active = active;
        this.parentId = parentId;
        this.version = version;
    }

    public Long getVersion() {
        return version;
    }

    public UUID getParentId() {
        return parentId;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getDescription() {
        return description;
    }

    public String getNameNormalized() {
        return nameNormalized;
    }

    public String getName() {
        return name;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getId() {
        return id;
    }

    public static Category create(UUID id, UUID userId, String name, String description, UUID parentId, Instant now) {
        return new Category(id, userId, name, normalize(name), description, now, true, parentId, null);
    }

    /** Nombre sin espacios exteriores y en minúsculas: base de la unicidad (sin distinguir mayúsculas). */
    public static String normalize(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    /** Solo cambian nombre y descripción; la jerarquía no se puede modificar. */
    public Category rename(String newName, String newDescription) {
        return new Category(id, userId, newName, normalize(newName), newDescription, createdAt, active, parentId,
                version);
    }

    public Category deactivate() {
        return new Category(id, userId, name, nameNormalized, description, createdAt, false, parentId, version);
    }

    public boolean isMain() {
        return parentId == null;
    }










}
