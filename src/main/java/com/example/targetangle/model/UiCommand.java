package com.example.targetangle.model;

import java.util.Map;

public record UiCommand(
        String action,             // "NAVIGATE", "OPEN_MODAL", "APPLY_FILTER", "NONE"
        String target,             // Например: "/orders" или "createOrderModal"
        Map<String, Object> params // Например: {"status": "NEW"}
) {}
