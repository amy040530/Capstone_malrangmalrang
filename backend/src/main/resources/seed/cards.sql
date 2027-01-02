-- 상황 카드 30장 초기 데이터 (PostgreSQL / H2 공용)
-- 원본: 노션 "상황 카드 30장 최종안" (2026-12-31 기준). 카드를 고치면 이 파일도 같이 고친다.
-- 대가 카드(tradeoff_text가 있는 카드)는 card_tags.weight = 2 (팀 확정 전 제안값)

INSERT INTO situation_cards (content, tradeoff_text, display_order, is_active) VALUES
('매주 월요일마다 지난주 업무 성과를 정리한 주간 보고서 작성하기', NULL, 1, TRUE),
('정해진 매뉴얼대로 똑같은 데이터 입력·검수 작업을 하루 종일 반복하기', NULL, 2, TRUE),
('엑셀·SQL로 복잡한 매출·지표 숫자를 뜯어보며 원인 분석하기', NULL, 3, TRUE),
('출근해서 퇴근할 때까지 자리에서 거의 안 일어나고 모니터만 바라보기', NULL, 4, TRUE),
('정해진 정답 없이 백지상태에서 새로운 캠페인·서비스 아이디어 짜내기', NULL, 5, TRUE),
('갑자기 터진 오류나 장애의 원인을 끝까지 파헤쳐 해결책 찾아내기', NULL, 6, TRUE),
('개발·디자인·영업 등 다른 팀과 수시로 메신저·회의하며 일정 조율하기', NULL, 7, TRUE),
('회의실이나 고객 앞에서 내 기획안을 PT 발표하고 상대 설득하기', NULL, 8, TRUE),
('처음 보는 외부 거래처나 고객의 문의 직접 응대하기', NULL, 9, TRUE),
('정해진 납기일과 마감 기한에 쫓기며 결과물을 제시간에 완성하기', NULL, 10, TRUE),
('신입 직원이 참고할 부서별 업무 절차 가이드북 만들기', NULL, 11, TRUE),
('매일 아침 여러 쇼핑몰의 상품 가격과 재고를 확인하고 업데이트하기', NULL, 12, TRUE),
('고객 설문 수백 건을 분석해 제품을 사지 않는 이유를 통계로 찾아내기', NULL, 13, TRUE),
('젊은 고객층을 겨냥한 새 브랜드 콘셉트와 마케팅 전략 구상하기', NULL, 14, TRUE),
('경쟁사 신제품이나 시장 반응이 바뀌면 진행 중인 업무의 방향과 우선순위를 바로 바꾸기', NULL, 15, TRUE),
('대규모 행사나 신제품 출시 전에는 준비가 끝날 때까지 며칠씩 늦게 퇴근하기', '대신 프로젝트가 잘 끝나면 성과급과 포상을 받는다', 16, TRUE),
('담당 지점이나 현장을 주기적으로 방문해 직접 점검하기', NULL, 17, TRUE),
('새벽 6시에 출근하는 오전조와 오후조를 번갈아 맡기', '대신 근무일에 따라 평일 낮 시간을 자유롭게 쓸 수 있다', 18, TRUE),
('팀원 없이 내가 맡은 업무를 혼자 관리하고 결과를 책임지기', NULL, 19, TRUE),
('해외 전시회에서 외국인 방문객에게 영어로 제품을 설명하고 상담하기', NULL, 20, TRUE),
('아침에 세운 계획이 갑자기 들어온 요청 때문에 하루에도 몇 번씩 바뀌는 환경에서 일하기', NULL, 21, TRUE),
('성수기 한두 달 동안은 매일 밤 10시까지 야근하기', '대신 비수기에는 정시 퇴근하고 휴가도 길게 쓸 수 있다', 22, TRUE),
('한 달에 한두 번 1박 2일로 지방 출장 다녀오기', NULL, 23, TRUE),
('근무표에 따라 남들 쉬는 주말·공휴일에 돌아가며 출근하기', '대신 주말 근무 수당이 따로 나온다', 24, TRUE),
('회의나 잡담 없이 이어폰 끼고 하루 종일 혼자 몰입해서 일하기', NULL, 25, TRUE),
('영어로 된 자료를 읽고, 해외 담당자와 영어로 메일·화상회의 하기', NULL, 26, TRUE),
('업무 중 반복해서 생기는 비효율을 찾아내 더 나은 방식으로 바꾸기', NULL, 27, TRUE),
('내 일을 끝내려면 다른 부서의 확인과 자료가 필요해서 여러 팀의 의견을 맞춰 가며 진행하기', NULL, 28, TRUE),
('매달 수십 명이 듣는 사내 교육이나 세미나에서 강의 진행하기', NULL, 29, TRUE),
('오래 거래해 온 파트너사 담당자들과 자주 연락하며 관계 관리하기', NULL, 30, TRUE);

-- 카드-태그 연결 (카드는 display_order, 태그는 code로 찾는다)
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 1 AND t.code = 'WORK_DOC';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 2 AND t.code = 'WORK_REPEAT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 3 AND t.code = 'WORK_DATA';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 4 AND t.code = 'WORK_MONITOR';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 5 AND t.code = 'WORK_PLAN';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 6 AND t.code = 'WORK_PROBLEM';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 7 AND t.code = 'COMM_TEAM';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 8 AND t.code = 'COMM_PRESENT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 9 AND t.code = 'COMM_EXT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 10 AND t.code = 'PACE_DEADLINE';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 11 AND t.code = 'WORK_DOC';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 12 AND t.code = 'WORK_REPEAT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 13 AND t.code = 'WORK_DATA';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 14 AND t.code = 'WORK_PLAN';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 15 AND t.code = 'PACE_DYNAMIC';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 2 FROM situation_cards c, tags t WHERE c.display_order = 16 AND t.code = 'PACE_OVERTIME';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 17 AND t.code = 'ENV_OUTSIDE';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 2 FROM situation_cards c, tags t WHERE c.display_order = 18 AND t.code = 'ENV_SHIFT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 19 AND t.code = 'ENV_INDIV';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 20 AND t.code = 'ENV_ENG';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 21 AND t.code = 'PACE_DYNAMIC';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 2 FROM situation_cards c, tags t WHERE c.display_order = 22 AND t.code = 'PACE_OVERTIME';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 23 AND t.code = 'ENV_OUTSIDE';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 2 FROM situation_cards c, tags t WHERE c.display_order = 24 AND t.code = 'ENV_SHIFT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 25 AND t.code = 'ENV_INDIV';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 26 AND t.code = 'ENV_ENG';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 27 AND t.code = 'WORK_PROBLEM';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 28 AND t.code = 'COMM_TEAM';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 29 AND t.code = 'COMM_PRESENT';
INSERT INTO card_tags (card_id, tag_id, weight) SELECT c.id, t.id, 1 FROM situation_cards c, tags t WHERE c.display_order = 30 AND t.code = 'COMM_EXT';
