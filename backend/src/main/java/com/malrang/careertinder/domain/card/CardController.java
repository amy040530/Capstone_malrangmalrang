package com.malrang.careertinder.domain.card;

import com.malrang.careertinder.domain.card.dto.CardListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "카드", description = "상황 카드 (F1)")
@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @Operation(summary = "상황 카드 전체 목록")
    @GetMapping
    public CardListResponse getCards() {
        return cardService.getCards();
    }
}
