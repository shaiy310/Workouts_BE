package com.YaakoviCorp.Fit1337.model;

import java.time.LocalDate;
import java.util.List;

public record WeightChangeSummaryEntry(
        long weightChangeCount,
        LocalDate latestEventAt
) {}

