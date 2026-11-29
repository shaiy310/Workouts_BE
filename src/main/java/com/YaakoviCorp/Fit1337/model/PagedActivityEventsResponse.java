package com.YaakoviCorp.Fit1337.model;

import java.util.List;

public record PagedActivityEventsResponse(
        List<ActivityEvent> items,
        long totalCount,
        int page,
        int size
) {}
