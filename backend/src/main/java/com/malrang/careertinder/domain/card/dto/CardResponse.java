package com.malrang.careertinder.domain.card.dto;

public record CardResponse(
        Long cardId,
        int order,
        String category,
        String content,
        String tradeoffText
) {
}
