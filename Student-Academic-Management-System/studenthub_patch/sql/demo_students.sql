-- OPTIONAL demo records for the LIVE database schema shown in phpMyAdmin.
-- Inserts 1,000 students only. Does not delete or overwrite existing students.
-- Run in phpMyAdmin after selecting student_academic_db.
DELIMITER $$
DROP PROCEDURE IF EXISTS add_studenthub_demo_students$$
CREATE PROCEDURE add_studenthub_demo_students()
BEGIN
  DECLARE i INT DEFAULT 1;
  DECLARE firsts TEXT DEFAULT 'Ayesha|Fatima|Hafsa|Maryam|Zainab|Ali|Ahmed|Hamza|Usman|Bilal|Sara|Hira|Maham|Abdullah|Umar|Areeba|Noor|Laiba|Daniyal|Saad';
  DECLARE lasts TEXT DEFAULT 'Khan|Ahmed|Malik|Raza|Shah|Iqbal|Hussain|Butt|Sheikh|Siddiqui|Javed|Akhtar|Qureshi|Abbasi|Farooq';
  DECLARE fathers TEXT DEFAULT 'Muhammad Khan|Ahmed Raza|Abdul Malik|Imran Shah|Khalid Hussain|Naveed Ahmed|Tariq Iqbal|Asif Javed';
  DECLARE fn VARCHAR(60); DECLARE ln VARCHAR(60); DECLARE fy VARCHAR(120); DECLARE byear INT;
  WHILE i <= 1000 DO
    SET fn = SUBSTRING_INDEX(SUBSTRING_INDEX(firsts,'|',1 + MOD(i-1,20)),'|',-1);
    SET ln = SUBSTRING_INDEX(SUBSTRING_INDEX(lasts,'|',1 + MOD(i*7-1,15)),'|',-1);
    SET fy = SUBSTRING_INDEX(SUBSTRING_INDEX(fathers,'|',1 + MOD(i*3-1,8)),'|',-1);
    SET byear = CASE MOD(i-1,4) WHEN 0 THEN 2024 WHEN 1 THEN 2023 WHEN 2 THEN 2022 ELSE 2021 END;
    INSERT IGNORE INTO students
      (registration_no, first_name, last_name, father_name, gender, phone, email, program_name, batch_year, admission_date, current_semester, enrollment_status)
    VALUES
      (CONCAT('DEMO-',LPAD(i,4,'0')), fn, ln, fy,
       IF(MOD(i,2)=0,'Female','Male'), CONCAT('03',LPAD(MOD(300000000+i*7919,999999999),9,'0')),
       CONCAT('demo',i,'@example.com'),'BS Software Engineering',byear,
       STR_TO_DATE(CONCAT(byear,'-09-01'),'%Y-%m-%d'),1+MOD(i-1,8),'ACTIVE');
    SET i=i+1;
  END WHILE;
END$$
CALL add_studenthub_demo_students()$$
DROP PROCEDURE add_studenthub_demo_students$$
DELIMITER ;
SELECT COUNT(*) AS total_students FROM students;
