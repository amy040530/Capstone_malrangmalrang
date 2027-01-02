package com.malrang.careertinder.domain.card;

import com.malrang.careertinder.domain.card.dto.CardListResponse;
import com.malrang.careertinder.domain.card.dto.CardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardService {

    private final SituationCardRepository cardRepository;
    private final CardTagRepository cardTagRepository;

    public CardListResponse getCards() {
        // 카드마다 첫 번째 태그의 카테고리를 라벨로 쓴다 (태그 자체는 화면에 보여주지 않는다)
        Map<Long, String> categoryByCardId = new HashMap<>();
        for (CardTag cardTag : cardTagRepository.findAll()) {
            categoryByCardId.putIfAbsent(cardTag.getCard().getId(), cardTag.getTag().getCategory().name());
        }

        List<CardResponse> cards = cardRepository.findAllByIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(card -> new CardResponse(
                        card.getId(),
                        card.getDisplayOrder(),
                        categoryByCardId.get(card.getId()),
                        card.getContent(),
                        card.getTradeoffText()))
                .toList();

        return new CardListResponse(cards.size(), cards);
    }
}
