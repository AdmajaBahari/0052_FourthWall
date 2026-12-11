USE fourthwall;

-- Streak membaca (SRS REQ-PRG-8)
ALTER TABLE users
    ADD COLUMN streak_saat_ini INT UNSIGNED NOT NULL DEFAULT 0,
    ADD COLUMN tanggal_aktif_terakhir DATE NULL;

-- Chapter terbaru dan status terbit (SRS REQ-MNH-1)
ALTER TABLE manhwa
    ADD COLUMN chapter_terbaru INT UNSIGNED NOT NULL DEFAULT 0,
    ADD COLUMN status_terbit ENUM('Ongoing', 'Tamat') NOT NULL DEFAULT 'Ongoing';