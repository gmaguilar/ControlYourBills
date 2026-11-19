package org.openapitools.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.openapitools.entity.Bill;
import org.openapitools.entity.BillFilter;
import org.openapitools.entity.BillStatus;
import org.openapitools.entity.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BillSearchRepository {

    private static final String FROM = " FROM bill WHERE user_id = :ownerId AND is_active = :active";
    private static final RowMapper<Bill> MAPPER = BillSearchRepository::map;

    private final NamedParameterJdbcTemplate jdbc;

    public BillSearchRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    public Page<Bill> search(BillFilter filter, Pageable pageable) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ownerId", filter.ownerId().toString())
                .addValue("active", filter.active() ? 1 : 0);
        StringBuilder where = new StringBuilder();
        if (filter.categoryId() != null) {
            where.append(" AND category_id = :categoryId");
            params.addValue("categoryId", filter.categoryId().toString());
        }
        if (filter.status() != null) {
            where.append(" AND status = :status");
            params.addValue("status", filter.status().name());
        }
        if (filter.paymentMethod() != null) {
            where.append(" AND payment_method = :paymentMethod");
            params.addValue("paymentMethod", filter.paymentMethod().name());
        }
        if (filter.from() != null) {
            where.append(" AND creation_date >= :from");
            params.addValue("from", utc(filter.from()));
        }
        if (filter.to() != null) {
            where.append(" AND creation_date <= :to");
            params.addValue("to", utc(filter.to()));
        }
        if (filter.minQuantity() != null) {
            where.append(" AND quantity >= :minQuantity");
            params.addValue("minQuantity", filter.minQuantity());
        }
        if (filter.maxQuantity() != null) {
            where.append(" AND quantity <= :maxQuantity");
            params.addValue("maxQuantity", filter.maxQuantity());
        }
        if (filter.text() != null && !filter.text().isBlank()) {
            where.append(" AND UPPER(description) LIKE :text ESCAPE '\\'");
            params.addValue("text", "%" + escapeLike(filter.text().strip()).toUpperCase(Locale.ROOT) + "%");
        }
        if (filter.partakerId() != null) {
            where.append(" AND partaker_id = :partakerId");
            params.addValue("partakerId", filter.partakerId().toString());
        }

        Long total = jdbc.queryForObject("SELECT COUNT(*)" + FROM + where, params, Long.class);
        params.addValue("offset", pageable.getOffset()).addValue("size", pageable.getPageSize());
        List<Bill> content = jdbc.query("SELECT *" + FROM + where
                + " ORDER BY creation_date DESC, id DESC OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY", params, MAPPER);
        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }


    static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static LocalDateTime utc(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private static Bill map(ResultSet rs, int rowNum) throws SQLException {
        return new Bill(
                UUID.fromString(rs.getString("id")),
                UUID.fromString(rs.getString("user_id")),
                uuid(rs.getString("partaker_id")),
                UUID.fromString(rs.getString("category_id")),
                rs.getBigDecimal("quantity"),
                rs.getString("description"),
                BillStatus.valueOf(rs.getString("status")),
                PaymentMethod.valueOf(rs.getString("payment_method")),
                instant(rs.getObject("creation_date", LocalDateTime.class)),
                instant(rs.getObject("update_date", LocalDateTime.class)),
                instant(rs.getObject("delete_date", LocalDateTime.class)),
                rs.getInt("is_active") == 1,
                rs.getLong("version"));
    }

    private static UUID uuid(String value) {
        return value == null ? null : UUID.fromString(value);
    }

    private static Instant instant(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }
}
