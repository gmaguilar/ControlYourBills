package org.openapitools.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Gasto de un usuario. 
 */
@Table("BILL") // Oracle: los nombres explícitos se citan tal cual y las tablas sin comillas son MAYÚSCULAS
public class Bill {

    @Id
    private final UUID id;
    private final UUID userId;
    private final UUID partakerId;
    private final UUID categoryId;
    private final BigDecimal quantity;
    private final String description;
    private final BillStatus status;
    private final PaymentMethod paymentMethod;
    private final LocalDateTime creationDate;
    private final LocalDateTime updateDate;
    private final LocalDateTime deleteDate;
    @Column("IS_ACTIVE")
    private final boolean active;
    @Version
    private final Long version;

    public Bill(UUID id, UUID userId, UUID partakerId, UUID categoryId, BigDecimal quantity, String description,
                BillStatus status, PaymentMethod paymentMethod, Instant creationDate, Instant updateDate,
                Instant deleteDate, boolean active, Long version) {
        this(id, userId, partakerId, categoryId, quantity, description, status, paymentMethod, toUtc(creationDate),
                toUtc(updateDate), toUtc(deleteDate), active, version);
    }

    @PersistenceCreator
    private Bill(UUID id, UUID userId, UUID partakerId, UUID categoryId, BigDecimal quantity, String description,
                 BillStatus status, PaymentMethod paymentMethod, LocalDateTime creationDate, LocalDateTime updateDate,
                 LocalDateTime deleteDate, boolean active, Long version) {
        this.id = id;
        this.userId = userId;
        this.partakerId = partakerId;
        this.categoryId = categoryId;
        this.quantity = quantity;
        this.description = description;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.creationDate = creationDate;
        this.updateDate = updateDate;
        this.deleteDate = deleteDate;
        this.active = active;
        this.version = version;
    }

    /** Gasto nuevo: estado PENDIENTE, activo y sin partícipe. */
    public static Bill create(UUID id, UUID userId, BigDecimal quantity, String description, UUID categoryId,
                              PaymentMethod paymentMethod, Instant now) {
        return new Bill(id, userId, null, categoryId, quantity, description, BillStatus.PENDIENTE, paymentMethod, now,
                now, null, true, null);
    }

    /** Reemplaza los datos editables. No cambia propietario, estado ni partícipe. */
    public Bill update(BigDecimal newQuantity, String newDescription, UUID newCategoryId,
                       PaymentMethod newPaymentMethod, Instant now) {
        return new Bill(id, userId, partakerId, newCategoryId, newQuantity, newDescription, status, newPaymentMethod,
                creationDate, toUtc(now), deleteDate, active, version);
    }

    /** Borrado lógico. */
    public Bill delete(Instant now) {
        return new Bill(id, userId, partakerId, categoryId, quantity, description, status, paymentMethod,
                creationDate, toUtc(now), toUtc(now), false, version);
    }

    public boolean isOwnedBy(UUID user) {
        return userId.equals(user);
    }

    public boolean isShared() {
        return partakerId != null;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getPartakerId() { return partakerId; }
    public UUID getCategoryId() { return categoryId; }
    public BigDecimal getQuantity() { return quantity; }
    public String getDescription() { return description; }
    public BillStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public Instant getCreationDate() { return fromUtc(creationDate); }
    public Instant getUpdateDate() { return fromUtc(updateDate); }
    public Instant getDeleteDate() { return fromUtc(deleteDate); }
    public boolean isActive() { return active; }
    public Long getVersion() { return version; }

    private static LocalDateTime toUtc(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private static Instant fromUtc(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }
}
