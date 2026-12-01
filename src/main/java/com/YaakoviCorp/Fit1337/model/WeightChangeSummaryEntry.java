package com.YaakoviCorp.Fit1337.model;

import java.time.LocalDate;

public record WeightChangeSummaryEntry(
        long weightChangeCount,
        LocalDate latestEventAt) {
}
