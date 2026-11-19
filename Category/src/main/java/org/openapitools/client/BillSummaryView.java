package org.openapitools.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Visualización de un gasto de Bills (campos de BillSummary). Los demás campos de la respuesta se ignoran. */
public record BillSummaryView(UUID billId, BigDecimal quantity, String description, Instant creationDate) {
}
