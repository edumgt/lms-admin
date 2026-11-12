-- 100 clearly tagged consultation requests linked to existing student and guardian records.
-- 40 completed past appointments, 10 reserved today, 50 reserved in the next 50 days.
-- Re-running inserts only missing tagged rows; existing customer records are not changed.
SET NAMES utf8mb4;

CREATE TEMPORARY TABLE demo_consult_pool AS
SELECT ROW_NUMBER() OVER (ORDER BY s.sn) AS rn,
       s.sn AS student_sn, s.name AS student_name, s.school AS student_school,
       s.grade AS student_grade, g.name AS guardian_name, g.phone AS guardian_phone
FROM lms_student s
JOIN lms_guardian g ON g.sn = s.guardian_sn
WHERE s.status <> 'WITHDRAWN';

CREATE TEMPORARY TABLE demo_consult_seq AS
SELECT tens.d * 10 + ones.d + 1 AS seq
FROM (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
      UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) ones
CROSS JOIN (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) tens;

CREATE TEMPORARY TABLE demo_consult_rows AS
SELECT n.seq, p.student_sn, p.student_name, p.student_school, p.student_grade,
       p.guardian_name, p.guardian_phone,
       TIMESTAMP(CASE WHEN n.seq <= 40 THEN DATE_SUB(CURDATE(), INTERVAL (41 - n.seq) DAY)
                      WHEN n.seq <= 50 THEN CURDATE()
                      ELSE DATE_ADD(CURDATE(), INTERVAL (n.seq - 50) DAY) END,
                 MAKETIME(10 + MOD(n.seq - 1, 10), MOD(n.seq - 1, 3) * 20, 0)) AS appointment_at
FROM demo_consult_seq n
JOIN demo_consult_pool p ON p.rn = MOD(n.seq - 1, (SELECT COUNT(*) FROM demo_consult_pool)) + 1;

START TRANSACTION;
INSERT INTO lms_intake
    (kind, student_name, student_school, student_grade, guardian_name, guardian_phone,
     preferred_at, message, source, status, reserved_at, assigned_to, student_sn,
     privacy_consent, created_at)
SELECT 'CONSULT', r.student_name, r.student_school, r.student_grade,
       r.guardian_name, r.guardian_phone, r.appointment_at,
       CONCAT('[DEMO-CONSULT-20261112-', LPAD(r.seq, 3, '0'), '] ',
              IF(MOD(r.seq, 2) = 0, '학부모', '학생'), ' 상담 요청 · ',
              CASE MOD(r.seq, 4) WHEN 0 THEN '학습 진단' WHEN 1 THEN '내신 대비'
                                 WHEN 2 THEN '숙제·오답' ELSE '반 배정' END, ' (시연 데이터)'),
       IF(MOD(r.seq, 2) = 0, 'PHONE', 'VISIT'),
       IF(r.seq <= 40, 'DONE', 'RESERVED'), r.appointment_at,
       IF(MOD(r.seq, 3) = 0, 'admin1111', 'superadmin'), r.student_sn, 'N',
       IF(r.seq <= 40,
          TIMESTAMP(DATE_SUB(DATE(r.appointment_at), INTERVAL 7 DAY), '09:00:00'),
          TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL (1 + MOD(r.seq, 14)) DAY), '09:00:00'))
FROM demo_consult_rows r
WHERE NOT EXISTS (
    SELECT 1 FROM lms_intake i
    WHERE i.message LIKE CONCAT('[DEMO-CONSULT-20261112-', LPAD(r.seq, 3, '0'), ']%')
);
COMMIT;

SELECT COUNT(*) AS seeded,
       SUM(DATE(reserved_at) < CURDATE()) AS past,
       SUM(DATE(reserved_at) = CURDATE()) AS today,
       SUM(DATE(reserved_at) > CURDATE()) AS future,
       COUNT(DISTINCT student_sn) AS linked_students
FROM lms_intake
WHERE message LIKE '[DEMO-CONSULT-20261112-%';
