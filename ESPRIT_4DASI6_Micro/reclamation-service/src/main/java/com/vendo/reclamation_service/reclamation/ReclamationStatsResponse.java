package com.vendo.reclamation_service.reclamation;

import java.util.Map;

public record ReclamationStatsResponse(
        long total,
        Map<ReclamationStatus, Long> byStatus,
        Map<Priority, Long> byPriority
) {}
