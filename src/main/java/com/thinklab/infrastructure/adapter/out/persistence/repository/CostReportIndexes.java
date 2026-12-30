package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.thinklab.kit.data.DeclaredIndexes;
import io.micronaut.context.annotation.Property;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The indexes of the collection, which the kit creates at startup (kit ADR-012). The same report sent twice is one report, the other serves
 * the month and the list, and an old one is forgotten after {@code thinklab.cloud-cost.report-retention-days}.
 */
@Singleton
public class CostReportIndexes implements DeclaredIndexes {

    private final long retentionDays;

    public CostReportIndexes(@Property(name = "thinklab.cloud-cost.report-retention-days", defaultValue = "400") long retentionDays) {
        this.retentionDays = retentionDays;
    }

    @Override
    public String collection() {
        return CostReportMongoRepositoryAdapter.COLLECTION_NAME;
    }

    @Override
    public List<IndexModel> indexes() {
        return List.of(
                new IndexModel(Indexes.ascending("organisationId", "accountId", "day", "amountMinor"),
                        new IndexOptions().name("organisationId_1_accountId_1_day_1_amountMinor_1").unique(true)),
                new IndexModel(Indexes.ascending("organisationId", "accountId", "day", "reportedAt"),
                        new IndexOptions().name("organisationId_1_accountId_1_day_1_reportedAt_1")),
                new IndexModel(Indexes.ascending("reportedAt"), new IndexOptions().name("reportedAt_1").expireAfter(retentionDays, TimeUnit.DAYS)));
    }
}
