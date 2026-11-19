package org.openapitools.client;

import java.util.List;

public record BillsPage (List<BillSummaryView> content, long total) {
}
