
CREATE SCHEMA IF NOT EXISTS data;

CREATE TABLE IF NOT EXISTS data.users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    avatar_url TEXT,

    is_verified BOOLEAN DEFAULT FALSE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    locked BOOLEAN DEFAULT FALSE NOT NULL,

    meta JSONB,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS data.students (
    id UUID PRIMARY KEY,
    user_id UUID UNIQUE NOT NULL REFERENCES data.users(id) ON DELETE CASCADE,

    date_of_birth DATE,
    gender VARCHAR(10) CHECK (gender IN ('male', 'female', 'other')),

    address TEXT,
    city VARCHAR(100),
    district VARCHAR(100),
    bio TEXT,

    email VARCHAR(255),
    full_name VARCHAR(255),
    phone VARCHAR(11),
    avatar_url TEXT,

    education_level VARCHAR(50),
    university VARCHAR(255),
    major VARCHAR(255),
    graduation_year INTEGER,
    teaching_experience INTEGER CHECK (teaching_experience >= 0),

    hourly_rate_min DECIMAL(10, 2) CHECK (hourly_rate_min >= 0),
    hourly_rate_max DECIMAL(10, 2) CHECK (hourly_rate_max >= hourly_rate_min),

    rating DECIMAL(3, 2) DEFAULT 0.00 CHECK (rating >= 0 AND rating <= 5),
    total_reviews INTEGER DEFAULT 0 CHECK (total_reviews >= 0),
    total_students INTEGER DEFAULT 0 CHECK (total_students >= 0),

    is_featured BOOLEAN DEFAULT FALSE,
    is_available BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT FALSE,
    locked BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Master data: Subjects
CREATE TABLE IF NOT EXISTS data.subjects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Master data: Grades
CREATE TABLE IF NOT EXISTS data.grades (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    level VARCHAR(50),  -- THCS, THPT
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Junction tables với foreign key
CREATE TABLE IF NOT EXISTS data.student_subjects (
    student_id UUID NOT NULL REFERENCES data.students(id) ON DELETE CASCADE,
    subject_id UUID NOT NULL REFERENCES data.subjects(id) ON DELETE CASCADE,
    proficiency_level VARCHAR(50),  -- BASIC, INTERMEDIATE, ADVANCED, EXPERT
    years_of_experience INTEGER CHECK (years_of_experience >= 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (student_id, subject_id)
);

CREATE TABLE IF NOT EXISTS data.student_grades (
    student_id UUID NOT NULL REFERENCES data.students(id) ON DELETE CASCADE,
    grade_id UUID NOT NULL REFERENCES data.grades(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (student_id, grade_id)
);

-- Indexes for performance
CREATE INDEX idx_student_subjects_student ON data.student_subjects(student_id);
CREATE INDEX idx_student_subjects_subject ON data.student_subjects(subject_id);
CREATE INDEX idx_student_grades_student ON data.student_grades(student_id);
CREATE INDEX idx_student_grades_grade ON data.student_grades(grade_id);

-- Seed data for Subjects
INSERT INTO data.subjects (code, name, category, display_order) VALUES
('MATH', 'Toán học', 'Tự nhiên', 1),
('PHYSICS', 'Vật lý', 'Tự nhiên', 2),
('CHEMISTRY', 'Hóa học', 'Tự nhiên', 3),
('BIOLOGY', 'Sinh học', 'Tự nhiên', 4),
('LITERATURE', 'Ngữ văn', 'Xã hội', 5),
('ENGLISH', 'Tiếng Anh', 'Ngoại ngữ', 6),
('HISTORY', 'Lịch sử', 'Xã hội', 7),
('GEOGRAPHY', 'Địa lý', 'Xã hội', 8),
('CIVIC_EDUCATION', 'Giáo dục công dân', 'Xã hội', 9),
('INFORMATICS', 'Tin học', 'Tự nhiên', 10)
ON CONFLICT (code) DO NOTHING;

-- Seed data for Grades
INSERT INTO data.grades (code, name, level, display_order) VALUES
('GRADE_1', 'Lớp 1', 'Tiểu học', 1),
('GRADE_2', 'Lớp 2', 'Tiểu học', 2),
('GRADE_3', 'Lớp 3', 'Tiểu học', 3),
('GRADE_4', 'Lớp 4', 'Tiểu học', 4),
('GRADE_5', 'Lớp 5', 'Tiểu học', 5),
('GRADE_6', 'Lớp 6', 'THCS', 6),
('GRADE_7', 'Lớp 7', 'THCS', 7),
('GRADE_8', 'Lớp 8', 'THCS', 8),
('GRADE_9', 'Lớp 9', 'THCS', 9),
('GRADE_10', 'Lớp 10', 'THPT', 10),
('GRADE_11', 'Lớp 11', 'THPT', 11),
('GRADE_12', 'Lớp 12', 'THPT', 12)
ON CONFLICT (code) DO NOTHING;

CREATE TABLE IF NOT EXISTS data.companys (
    id UUID PRIMARY KEY,
    user_id UUID UNIQUE NOT NULL REFERENCES data.users(id) ON DELETE CASCADE,

    address TEXT,
    city VARCHAR(100),
    district VARCHAR(100),

    contact_name VARCHAR(255),
    preferred_time VARCHAR(100),
    notes TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS data.student_achievements (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES data.students(id) ON DELETE CASCADE,

    title VARCHAR(255) NOT NULL,
    description TEXT,
    image_url TEXT,

    issued_at TIMESTAMP,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);
