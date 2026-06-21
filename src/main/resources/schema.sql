SET search_path TO s_dog_walk;

DROP TABLE IF EXISTS uploads CASCADE;
DROP TABLE IF EXISTS applications CASCADE;
DROP TABLE IF EXISTS dogs CASCADE;
DROP TABLE IF EXISTS walkers CASCADE;
DROP TABLE IF EXISTS breeds CASCADE;
DROP TABLE IF EXISTS owners CASCADE;

CREATE TABLE owners (
    mail VARCHAR(255) PRIMARY KEY,
    surname VARCHAR(150) NOT NULL,
    name VARCHAR(150) NOT NULL,
    patronymic VARCHAR(150) NULL,
    phone_number VARCHAR(20) NOT NULL CONSTRAINT uq_owners_phone UNIQUE
);

CREATE TABLE breeds (
    title VARCHAR(100) PRIMARY KEY,
    size VARCHAR(20) NOT NULL,
    wool_length VARCHAR(20) NOT NULL,
    CONSTRAINT chk_breeds_size CHECK (size IN ('мелкая', 'маленькая', 'средняя', 'крупная')),
    CONSTRAINT chk_breeds_wool CHECK (wool_length IN ('короткая', 'средняя', 'длинная', 'отсутствует'))
);

CREATE TABLE walkers (
    id_walker INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    work_experience TEXT NOT NULL,
    rate NUMERIC(12,2) NOT NULL,
    free_hours VARCHAR(255) NOT NULL,
    CONSTRAINT chk_walkers_rate CHECK (rate >= 0)
);

CREATE TABLE dogs (
    registration_number INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    mail VARCHAR(255) NOT NULL,
    title VARCHAR(100) NOT NULL,
    age SMALLINT NOT NULL,
    characteristics_features TEXT NULL,
    medical_contraindications TEXT NULL,
    CONSTRAINT chk_dogs_age CHECK (age > 0 AND age < 50),
    CONSTRAINT fk_dogs_owners FOREIGN KEY (mail) REFERENCES owners(mail) ON DELETE RESTRICT,
    CONSTRAINT fk_dogs_breeds FOREIGN KEY (title) REFERENCES breeds(title) ON DELETE RESTRICT
);

CREATE TABLE applications (
    record_number INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    registration_number INT NOT NULL,
    id_walker INT NOT NULL,
    application_date DATE NOT NULL,
    application_time TIME NOT NULL,
    duration_minutes INTEGER NOT NULL,
    cost NUMERIC(12,2) NOT NULL,
    CONSTRAINT chk_applications_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_applications_cost CHECK (cost >= 0),
    CONSTRAINT fk_applications_dogs FOREIGN KEY (registration_number) REFERENCES dogs(registration_number) ON DELETE RESTRICT,
    CONSTRAINT fk_applications_walkers FOREIGN KEY (id_walker) REFERENCES walkers(id_walker) ON DELETE RESTRICT
);

CREATE TABLE uploads (
    upload_id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    record_number INT NOT NULL,
    route_track TEXT NOT NULL,
    text_description TEXT NOT NULL,
    release_status VARCHAR(20) NOT NULL,
    CONSTRAINT chk_uploads_status CHECK (release_status IN ('не начато', 'в процессе', 'завершено')),
    CONSTRAINT fk_uploads_applications FOREIGN KEY (record_number) REFERENCES applications(record_number) ON DELETE CASCADE
);

CREATE INDEX idx_dogs_mail ON dogs(mail);
CREATE INDEX idx_dogs_title ON dogs(title);
CREATE INDEX idx_applications_dog ON applications(registration_number);
CREATE INDEX idx_applications_walker ON applications(id_walker);
CREATE INDEX idx_applications_date ON applications(application_date);
CREATE INDEX idx_uploads_record ON uploads(record_number);
CREATE INDEX idx_uploads_status ON uploads(release_status);