package com.malrang.careertinder.global.init;

import com.malrang.careertinder.domain.card.SituationCardRepository;
import com.malrang.careertinder.domain.tag.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;

/**
 * 서버를 켤 때 태그·카드 테이블이 비어 있으면 seed SQL을 넣는다.
 * 이미 데이터가 있으면 건너뛰어서, Supabase처럼 계속 남는 DB에서도 두 번 들어가지 않는다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final DataSource dataSource;
    private final TagRepository tagRepository;
    private final SituationCardRepository cardRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (tagRepository.count() == 0) {
            runScript("seed/tags.sql");
            log.info("태그 {}개를 넣었어요.", tagRepository.count());
        }
        if (cardRepository.count() == 0) {
            runScript("seed/cards.sql");
            log.info("상황 카드 {}장을 넣었어요.", cardRepository.count());
        }
    }

    private void runScript(String path) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection,
                    new EncodedResource(new ClassPathResource(path), StandardCharsets.UTF_8));
        }
    }
}
