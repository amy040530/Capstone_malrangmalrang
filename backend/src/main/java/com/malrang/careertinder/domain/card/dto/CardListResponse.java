package com.malrang.careertinder.domain.card.dto;

import java.util.List;

public record CardListResponse(
        int total,
        List<CardResponse> cards
) {
}
