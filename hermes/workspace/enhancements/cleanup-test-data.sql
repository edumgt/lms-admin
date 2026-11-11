-- LMS V1 개발 중 만든 테스트 데이터 정리 (2026-11-11 기준). 운영 전환 전에 한 번 실행한다. 실행 전 백업 필수.
-- 대상: 접수 1~14(curl/브라우저 테스트), 학생 2~4, 보호자, 반 1, 회차·출결·데일리 테스트, 숙제 1~2, 리포트 1~3, 알림 이력, AI 작업, 학생 사이트 테스트 회원 lmskim01.
-- 초기 룰·프롬프트(lms_rule_asset system 시드)와 레벨테스트 정의는 남긴다.
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM lms_notification;
DELETE FROM lms_report_schedule;
DELETE FROM lms_report;
DELETE FROM lms_homework_feedback;
DELETE FROM lms_homework_assignment;
DELETE FROM lms_homework;
DELETE FROM lms_daily_test_result;
DELETE FROM lms_attendance;
DELETE FROM lms_class_session;
DELETE FROM lms_class_student;
DELETE FROM lms_diagnosis;
DELETE FROM lms_test_answer;
DELETE FROM lms_test_attempt;
DELETE FROM lms_counsel_note;
DELETE FROM lms_intake_log;
DELETE FROM lms_intake;
DELETE FROM lms_student;
DELETE FROM lms_guardian;
DELETE FROM lms_class;
DELETE FROM lms_ai_job_log;
DELETE FROM lms_ai_job;
DELETE FROM lms_staff_role;              -- 역할 오버라이드(테스트로 준 TEACHER 등)
DELETE FROM wiz_member WHERE id = 'lmskim01';
DELETE FROM wiz_member WHERE id LIKE 'lmsdemo__';   -- 시드 학습 계정 (tools/seed/seed_demo.py)
DELETE FROM wiz_admin WHERE id LIKE 'tch0__';        -- 시드 강사 계정
SET FOREIGN_KEY_CHECKS = 1;
-- AUTO_INCREMENT 를 1 로 되돌리려면 각 테이블에 ALTER TABLE ... AUTO_INCREMENT = 1; (선택)
