package com.malrang.careertinder;

import com.malrang.careertinder.domain.card.SituationCardRepository;
import com.malrang.careertinder.domain.tag.TagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** local(H2) 프로필로 서버가 뜨고, 태그 16개·카드 30장이 들어가는지 확인 */
@SpringBootTest
class CareerTinderApplicationTests {

    @Autowired
    TagRepository tagRepository;

    @Autowired
    SituationCardRepository cardRepository;

    @Test
    void 서버가_뜨고_초기_데이터가_들어간다() {
        assertThat(tagRepository.count()).isEqualTo(16);
        assertThat(cardRepository.count()).isEqualTo(30);
    }
}
