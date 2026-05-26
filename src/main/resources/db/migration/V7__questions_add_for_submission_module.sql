START TRANSACTION;

-- Insert for question_id 20
INSERT INTO `question_master` (`question_id`, `question_module`, `question_text`, `question_type`, `question_text_hi`, `placeholder_text_en`, `placeholder_text_hi`)
SELECT 20, 6, 'In your own words, what is or was your mental health difficulty?', 0, 'मेरी मानसिक स्वास्थ्य कठिनाई क्या है या थी?', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `question_master` WHERE `question_id` = 20);

-- Insert for question_id 21
INSERT INTO `question_master` (`question_id`, `question_module`, `question_text`, `question_type`, `question_text_hi`, `placeholder_text_en`, `placeholder_text_hi`)
SELECT 21, 6, 'How has your mental health problem changed over time?', 0, 'मेरी मानसिक स्वास्थ्य समस्या समय के साथ कैसे बदली है?', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `question_master` WHERE `question_id` = 21);

-- Insert for question_id 22
INSERT INTO `question_master` (`question_id`, `question_module`, `question_text`, `question_type`, `question_text_hi`, `placeholder_text_en`, `placeholder_text_hi`)
SELECT 22, 6, 'What have you found most helpful and/or unhelpful in your mental health journey?', 0, 'मेरे मानसिक स्वास्थ्य यात्रा में सबसे सहायक और असहायक क्या रहा?', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `question_master` WHERE `question_id` = 22);

-- Insert for question_id 23
INSERT INTO `question_master` (`question_id`, `question_module`, `question_text`, `question_type`, `question_text_hi`, `placeholder_text_en`, `placeholder_text_hi`)
SELECT 23, 6, 'What were some turning points or moments of growth you experienced?', 0, 'मैंने कौन से मोड़ या विकास के क्षण अनुभव किए?', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `question_master` WHERE `question_id` = 23);

-- Insert for question_id 24
INSERT INTO `question_master` (`question_id`, `question_module`, `question_text`, `question_type`, `question_text_hi`, `placeholder_text_en`, `placeholder_text_hi`)
SELECT 24, 6, 'Write a message of hope for someone who will read your story.', 0, 'किसी को आशा का संदेश लिखें', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM `question_master` WHERE `question_id` = 24);

COMMIT;
