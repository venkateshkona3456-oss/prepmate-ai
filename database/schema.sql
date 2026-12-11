-- PrepMate AI MySQL Schema

CREATE DATABASE IF NOT EXISTS prepmate_ai;
USE prepmate_ai;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    college VARCHAR(180),
    branch VARCHAR(100),
    graduation_year INT,
    target_role VARCHAR(120) DEFAULT 'Software Engineer',
    target_companies VARCHAR(255) DEFAULT 'TCS, Infosys, Accenture',
    streak_days INT DEFAULT 1,
    readiness_score INT DEFAULT 45,
    points INT DEFAULT 0,
    last_active_date DATE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS aptitude_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(30) NOT NULL,
    topic VARCHAR(100) NOT NULL,
    difficulty VARCHAR(20) DEFAULT 'MEDIUM',
    question_text TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option CHAR(1) NOT NULL,
    explanation TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS aptitude_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    score_percent DOUBLE NOT NULL,
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS coding_problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    language VARCHAR(20) NOT NULL,
    difficulty VARCHAR(20) DEFAULT 'MEDIUM',
    topic VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    sample_input TEXT,
    sample_output TEXT,
    starter_code TEXT NOT NULL,
    solution_hint TEXT
);

CREATE TABLE IF NOT EXISTS coding_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    language VARCHAR(20) NOT NULL,
    submitted_code TEXT NOT NULL,
    ai_feedback TEXT,
    score INT DEFAULT 0,
    status VARCHAR(30) DEFAULT 'SUBMITTED',
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (problem_id) REFERENCES coding_problems(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS mock_interviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company VARCHAR(100) NOT NULL,
    interview_type VARCHAR(60) NOT NULL,
    role_title VARCHAR(100) NOT NULL,
    transcript TEXT,
    ai_evaluation TEXT,
    overall_score INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS resume_analyses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    target_role VARCHAR(120) NOT NULL,
    resume_text LONGTEXT NOT NULL,
    ats_score INT DEFAULT 0,
    strengths TEXT,
    missing_skills TEXT,
    recommendations TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS company_prep_modules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    category VARCHAR(30) NOT NULL DEFAULT 'SERVICE_BASED',
    logo_url VARCHAR(300),
    description TEXT,
    official_website VARCHAR(255),
    careers_page_url VARCHAR(255),
    track_name VARCHAR(140) NOT NULL,
    fresher_roles TEXT,
    job_description TEXT,
    required_skills TEXT,
    eligibility_criteria TEXT,
    selection_process TEXT,
    interview_rounds VARCHAR(255),
    interview_rounds_detailed TEXT,
    preparation_roadmap TEXT,
    difficulty_level VARCHAR(20) DEFAULT 'MEDIUM',
    exam_pattern TEXT NOT NULL,
    key_topics TEXT NOT NULL,
    sample_questions TEXT NOT NULL,
    tips TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS company_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    question_type VARCHAR(30) NOT NULL DEFAULT 'TECHNICAL',
    difficulty VARCHAR(20) DEFAULT 'MEDIUM',
    question_text TEXT NOT NULL,
    answer_text TEXT NOT NULL,
    explanation TEXT,
    java_solution TEXT,
    python_solution TEXT,
    sql_solution TEXT,
    interview_date DATE,
    source_type VARCHAR(30) DEFAULT 'STUDY_PRACTICE',
    source_label VARCHAR(180),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES company_prep_modules(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS student_target_companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_target_company (student_id, company_id),
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES company_prep_modules(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS student_saved_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    saved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_saved_question (student_id, question_id),
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES company_questions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS student_question_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    practiced BOOLEAN DEFAULT TRUE,
    practiced_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_question_progress (student_id, question_id),
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES company_questions(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES company_prep_modules(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS student_company_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    frequency VARCHAR(20) DEFAULT 'DAILY',
    completed BOOLEAN DEFAULT FALSE,
    task_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES company_prep_modules(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS daily_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(60) NOT NULL,
    estimated_minutes INT DEFAULT 30,
    completed BOOLEAN DEFAULT FALSE,
    task_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS admin_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(60) NOT NULL DEFAULT 'CODING',
    frequency VARCHAR(20) NOT NULL DEFAULT 'DAILY',
    estimated_minutes INT DEFAULT 30,
    points INT DEFAULT 20,
    due_date DATE,
    active BOOLEAN DEFAULT TRUE,
    company_id BIGINT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS student_task_completions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    admin_task_id BIGINT NOT NULL,
    completed BOOLEAN DEFAULT TRUE,
    completed_date DATE,
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_admin_task (student_id, admin_task_id),
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (admin_task_id) REFERENCES admin_tasks(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS placement_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    company VARCHAR(80) DEFAULT 'ALL',
    message TEXT NOT NULL,
    priority VARCHAR(20) DEFAULT 'INFO',
    active BOOLEAN DEFAULT TRUE,
    published_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS student_achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    badge_code VARCHAR(60) NOT NULL,
    badge_title VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    points_bonus INT DEFAULT 25,
    earned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_badge (student_id, badge_code),
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS career_guidance_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_query TEXT NOT NULL,
    ai_response LONGTEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS placement_drive_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_id BIGINT,
    company_name VARCHAR(100) NOT NULL,
    role_title VARCHAR(120) NOT NULL,
    current_stage VARCHAR(30) NOT NULL DEFAULT 'APTITUDE',
    aptitude_score INT,
    coding_score INT,
    technical_score INT,
    hr_score INT,
    overall_score INT,
    verdict VARCHAR(40),
    coding_prompt TEXT,
    coding_language VARCHAR(20) DEFAULT 'JAVA',
    coding_feedback TEXT,
    technical_transcript LONGTEXT,
    technical_feedback TEXT,
    hr_transcript LONGTEXT,
    hr_feedback TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS adaptive_aptitude_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    focus_category VARCHAR(30) NOT NULL DEFAULT 'ALL',
    current_difficulty VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    target_questions INT NOT NULL DEFAULT 5,
    answered_count INT NOT NULL DEFAULT 0,
    correct_count INT NOT NULL DEFAULT 0,
    score_percent DOUBLE DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    asked_question_ids TEXT,
    current_question_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS project_defense_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    project_title VARCHAR(160) NOT NULL,
    tech_stack VARCHAR(255) NOT NULL,
    project_description TEXT NOT NULL,
    target_role VARCHAR(120),
    transcript LONGTEXT,
    ai_evaluation TEXT,
    overall_score INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'IN_PROGRESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS group_discussion_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    topic VARCHAR(255) NOT NULL,
    stance VARCHAR(40) DEFAULT 'BALANCED',
    transcript LONGTEXT,
    ai_feedback TEXT,
    overall_score INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'IN_PROGRESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
