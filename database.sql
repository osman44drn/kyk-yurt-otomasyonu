SET NAMES utf8mb4;

DROP DATABASE IF EXISTS kyk_db;

CREATE DATABASE kyk_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kyk_db;

CREATE TABLE kullanicilar (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tc_no VARCHAR(11) NOT NULL UNIQUE,
  sifre VARCHAR(100) NOT NULL,
  ad_soyad VARCHAR(100) NOT NULL,
  oda_no VARCHAR(20) NULL,
  rol ENUM('OGRENCI', 'IDARE') NOT NULL DEFAULT 'OGRENCI',
  bakiye DECIMAL(10, 2) NOT NULL DEFAULT 500.00,
  yurtta_mi BOOLEAN NOT NULL DEFAULT TRUE,
  durum ENUM('AKTIF', 'ATILDI') NOT NULL DEFAULT 'AKTIF',
  atilma_nedeni VARCHAR(255) NULL,
  kayit_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ayrilis_tarihi DATETIME NULL
);

CREATE TABLE kantin_urunleri (
  id INT AUTO_INCREMENT PRIMARY KEY,
  isim VARCHAR(100) NOT NULL,
  fiyat DECIMAL(10, 2) NOT NULL,
  stok INT NOT NULL DEFAULT 0,
  gorsel_url VARCHAR(500) NULL
);

CREATE TABLE camasir_makineleri (
  id INT AUTO_INCREMENT PRIMARY KEY,
  makine_no VARCHAR(10) NOT NULL UNIQUE,
  makine_tipi ENUM('YIKAMA', 'KURUTMA') NOT NULL DEFAULT 'YIKAMA',
  durum ENUM('BOS', 'DOLU') NOT NULL DEFAULT 'BOS',
  kullanan_ad VARCHAR(100) NULL,
  oda_no VARCHAR(20) NULL,
  bitis_zamani DATETIME NULL
);

CREATE TABLE teknik_talepler (
  id INT AUTO_INCREMENT PRIMARY KEY,
  ogrenci_id INT NOT NULL,
  oda_no VARCHAR(20) NOT NULL,
  kategori VARCHAR(50) NOT NULL,
  aciklama TEXT NOT NULL,
  durum ENUM('BEKLIYOR', 'COZULDU') NOT NULL DEFAULT 'BEKLIYOR',
  tarih TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_teknik_talepler_ogrenci
    FOREIGN KEY (ogrenci_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE gunun_menusu (
  id INT AUTO_INCREMENT PRIMARY KEY,
  menu_icerigi TEXT NOT NULL,
  guncelleme_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE yemekhane_takvimi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tarih DATE NOT NULL UNIQUE,
  kahvalti TEXT NOT NULL,
  aksam_yemegi TEXT NOT NULL
);

CREATE TABLE asansorler (
  id INT AUTO_INCREMENT PRIMARY KEY,
  asansor_adi VARCHAR(50) NOT NULL,
  blok VARCHAR(20) NOT NULL,
  durum ENUM('CALISIYOR', 'BOZUK') NOT NULL DEFAULT 'CALISIYOR',
  aciklama VARCHAR(255) NULL
);

CREATE TABLE log_kayitlari (
  id INT AUTO_INCREMENT PRIMARY KEY,
  islem VARCHAR(100) NOT NULL,
  detay TEXT NULL,
  tarih TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE kantin_siparisleri (
  id INT AUTO_INCREMENT PRIMARY KEY,
  ogrenci_id INT NOT NULL,
  urun_id INT NULL,
  urun_adi VARCHAR(100) NOT NULL,
  fiyat DECIMAL(10, 2) NOT NULL,
  tarih TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_kantin_siparisleri_ogrenci
    FOREIGN KEY (ogrenci_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_kantin_siparisleri_urun
    FOREIGN KEY (urun_id) REFERENCES kantin_urunleri(id)
    ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE giris_cikis_log (
  id INT AUTO_INCREMENT PRIMARY KEY,
  ogrenci_id INT NOT NULL,
  ad_soyad VARCHAR(100) NOT NULL,
  oda_no VARCHAR(20) NULL,
  islem_tipi ENUM('GIRIS', 'CIKIS') NOT NULL,
  gec_giris BOOLEAN NOT NULL DEFAULT FALSE,
  tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_giris_cikis_ogrenci
    FOREIGN KEY (ogrenci_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE izin_talepleri (
  id INT AUTO_INCREMENT PRIMARY KEY,
  ogrenci_id INT NOT NULL,
  ad_soyad VARCHAR(100) NOT NULL,
  oda_no VARCHAR(20) NULL,
  baslangic_tarihi DATE NOT NULL,
  bitis_tarihi DATE NOT NULL,
  gidecegi_yer VARCHAR(100) NOT NULL,
  durum ENUM('BEKLIYOR', 'ONAYLANDI', 'REDDEDILDI') NOT NULL DEFAULT 'BEKLIYOR',
  tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_izin_talepleri_ogrenci
    FOREIGN KEY (ogrenci_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE duyurular (
  id INT AUTO_INCREMENT PRIMARY KEY,
  baslik VARCHAR(100) NOT NULL,
  icerik TEXT NOT NULL,
  tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sikayetler (
  id INT AUTO_INCREMENT PRIMARY KEY,
  sikayet_edilen_id INT NOT NULL,
  sikayet_edilen_ad VARCHAR(100) NOT NULL,
  oda_no VARCHAR(20) NULL,
  neden TEXT NOT NULL,
  baslatan_id INT NOT NULL,
  baslatan_ad VARCHAR(100) NOT NULL,
  imza_sayisi INT NOT NULL DEFAULT 1,
  durum ENUM('IMZA_TOPLANIYOR', 'IDAREYE_ILETILDI', 'ISLEM_YAPILDI', 'REDDEDILDI') NOT NULL DEFAULT 'IMZA_TOPLANIYOR',
  tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_sikayet_edilen
    FOREIGN KEY (sikayet_edilen_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_sikayet_baslatan
    FOREIGN KEY (baslatan_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE sikayet_imzalari (
  id INT AUTO_INCREMENT PRIMARY KEY,
  sikayet_id INT NOT NULL,
  ogrenci_id INT NOT NULL,
  tarih DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_sikayet_ogrenci (sikayet_id, ogrenci_id),
  CONSTRAINT fk_imza_sikayet
    FOREIGN KEY (sikayet_id) REFERENCES sikayetler(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_imza_ogrenci
    FOREIGN KEY (ogrenci_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE sosyal_alanlar (
  id INT AUTO_INCREMENT PRIMARY KEY,
  alan_adi VARCHAR(100) NOT NULL,
  kapasite INT NOT NULL,
  aciklama VARCHAR(255) NULL,
  durum ENUM('ACIK', 'BAKIMDA') NOT NULL DEFAULT 'ACIK'
);

CREATE TABLE randevular (
  id INT AUTO_INCREMENT PRIMARY KEY,
  ogrenci_id INT NOT NULL,
  ad_soyad VARCHAR(100) NOT NULL,
  oda_no VARCHAR(20) NULL,
  alan_id INT NOT NULL,
  alan_adi VARCHAR(100) NOT NULL,
  tarih DATE NOT NULL,
  saat_dilimi VARCHAR(30) NOT NULL,
  hizmet_detayi VARCHAR(100) NULL,
  durum ENUM('AKTIF', 'IPTAL') NOT NULL DEFAULT 'AKTIF',
  olusturma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_randevu_ogrenci
    FOREIGN KEY (ogrenci_id) REFERENCES kullanicilar(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_randevu_alan
    FOREIGN KEY (alan_id) REFERENCES sosyal_alanlar(id)
    ON DELETE CASCADE ON UPDATE CASCADE
);

INSERT INTO kullanicilar (tc_no, sifre, ad_soyad, oda_no, rol, bakiye, yurtta_mi, durum, atilma_nedeni, kayit_tarihi, ayrilis_tarihi) VALUES
  ('11111111111', '1234', 'Şener Şen (Yurt Müdürü)', 'Yönetim', 'IDARE', 0.00, TRUE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 180 DAY), NULL),
  ('22222222222', '1234', 'Barış Manço', '204', 'OGRENCI', 540.00, TRUE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 75 DAY), NULL),
  ('33333333333', '1234', 'Cem Karaca', '305', 'OGRENCI', 420.00, TRUE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 60 DAY), NULL),
  ('44444444444', '1234', 'Müslüm Gürses', '108', 'OGRENCI', 350.00, FALSE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 45 DAY), NULL),
  ('55555555555', '1234', 'Neşet Ertaş', '412', 'OGRENCI', 600.00, TRUE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 18 DAY), NULL),
  ('66666666666', '1234', 'Kemal Sunal', '210', 'OGRENCI', 280.00, FALSE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 11 DAY), NULL),
  ('77777777777', '1234', 'Ferdi Tayfur', '302', 'OGRENCI', 475.00, TRUE, 'AKTIF', NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), NULL),
  ('88888888888', '1234', 'Murat Yılmaz', '314', 'OGRENCI', 120.00, FALSE, 'ATILDI', 'Yurt disiplin kuralları ihlali (3 imzalı şikayet)', DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY));

INSERT INTO kantin_urunleri (isim, fiyat, stok, gorsel_url) VALUES
  ('Patos', 45.00, 60, '/img/patos.jpg'),
  ('Kumru', 35.00, 30, '/img/kumru.jpg'),
  ('2023 Model Aşiret Paket Passat', 500.00, 1, '/img/passat.jpg'),
  ('Dur Tabelası', 250.00, 3, '/img/dur_tabelasi.jpg'),
  ('Karışık Tost', 40.00, 45, '/img/tost.jpg'),
  ('Kettle', 450.00, 5, '/img/kettle.jpg'),
  ('Peugeot Ön Far Sıfır Ayarında', 4500.00, 2, '/img/far.jpg'),
  ('Avometre', 199.00, 8, '/img/avometre.jpg'),
  ('Patso', 31.00, 40, '/img/patso.jpg'),
  ('7 Nolu Otobüs', 24.00, 1, '/img/otobus.jpg');

INSERT INTO camasir_makineleri (makine_no, makine_tipi, durum, kullanan_ad, oda_no, bitis_zamani) VALUES
  ('M-1', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-2', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-3', 'YIKAMA', 'DOLU', 'Müslüm Gürses', '108', DATE_ADD(NOW(), INTERVAL 35 MINUTE)),
  ('M-4', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-5', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-6', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-7', 'YIKAMA', 'DOLU', 'Cem Karaca', '305', DATE_ADD(NOW(), INTERVAL 50 MINUTE)),
  ('M-8', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-9', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-10', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-11', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-12', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-13', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-14', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-15', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-16', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-17', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-18', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-19', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-20', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-21', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-22', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-23', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-24', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('M-25', 'YIKAMA', 'BOS', NULL, NULL, NULL),
  ('K-1', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-2', 'KURUTMA', 'DOLU', 'Neşet Ertaş', '412', DATE_ADD(NOW(), INTERVAL 40 MINUTE)),
  ('K-3', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-4', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-5', 'KURUTMA', 'DOLU', 'Kemal Sunal', '210', DATE_ADD(NOW(), INTERVAL 55 MINUTE)),
  ('K-6', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-7', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-8', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-9', 'KURUTMA', 'BOS', NULL, NULL, NULL),
  ('K-10', 'KURUTMA', 'BOS', NULL, NULL, NULL);

INSERT INTO asansorler (asansor_adi, blok, durum, aciklama) VALUES
  ('Asansör 1', 'A Blok', 'CALISIYOR', 'Sorunsuz çalışıyor'),
  ('Asansör 2', 'A Blok', 'CALISIYOR', 'Sorunsuz çalışıyor'),
  ('Asansör 3', 'B Blok', 'BOZUK', 'Periyodik bakım / Kapı sensörü arızası'),
  ('Asansör 4', 'B Blok', 'CALISIYOR', 'Sorunsuz çalışıyor');

INSERT INTO teknik_talepler (ogrenci_id, oda_no, kategori, aciklama, durum) VALUES
  (6, '210', 'Elektrik', 'Çalışma masası lambası yanıp sönüyor.', 'BEKLIYOR'),
  (7, '302', 'İnternet', 'Wi-Fi 3. katta kopuyor.', 'BEKLIYOR'),
  (2, '204', 'Banyo', 'Lavabo musluğu contası değiştirildi.', 'COZULDU');

INSERT INTO gunun_menusu (menu_icerigi) VALUES
  ('Kahvaltı: Sade Omlet, Patates Kızartması, Milföy Börek, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1145 KKAL) | Akşam: Ezogelin/Toyga Çorba, İzmir Köfte/Tavuk Sote/Brokoli Karnabahar Graten, Şehriyeli Pirinç Pilavı, Acılı Ezme, Çeyrek Ekmek, Su (876-971 KKAL)');

INSERT INTO yemekhane_takvimi (tarih, kahvalti, aksam_yemegi) VALUES
  ('2026-12-01', 'Kaşarlı Omlet, Sosis Kızartma, Dere Otlu Poğaça, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1100 KKAL)', 'Mercimek/Şehriye Çorba, Tavuk Fajita/Biber Dolma (yoğurt ile), Salçalı Makarna, Çoban Salata, Çeyrek Ekmek, Su (943-1068 KKAL)'),
  ('2026-12-02', 'Haşlanmış Yumurta, Patates Kavurması, Simit, Yöresel Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (825 KKAL)', 'Ezogelin/Düğün Çorba, Nohut Yemeği/Piliç Roti/Sebze Graten, Sade Bulgur Pilavı, Kadayıf (Cevizli), Turşu, Çeyrek Ekmek, Su (1174-1221 KKAL)'),
  ('2026-12-03', 'Sucuklu Omlet, Mevsim Sebzeleri Söğüş, Milföy Börek, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (808 KKAL)', 'Domates/Tavuk Çorba, Karışık Musakka/Ispanak Kavurma (yoğurt ile), Şehriyeli Pirinç Pilavı, Karışık Salata, Çeyrek Ekmek, Su (671-806 KKAL)'),
  ('2026-12-04', 'Haşlanmış Yumurta, Patates Kızartması, Karışık Pizza, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1250 KKAL)', 'Mercimek/Yayla Çorba, Tavuk Külbastı/Kabak Kalye, Soslu Makarna, Pembe Sultan, Çeyrek Ekmek, Su (711-1103 KKAL)'),
  ('2026-12-05', 'Peynirli Omlet, Karışık Kızartma, Pişi + Domates-Salatalık, Labne Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1084 KKAL)', 'Ezogelin/Anadolu Çorba, Sultan Kebabı/Tavuk Sote/Bamya Yemeği, Şehriyeli Bulgur Pilavı, Cacık, Çeyrek Ekmek, Su (784-1138 KKAL)'),
  ('2026-12-06', 'Haşlanmış Yumurta, Soslu Sucuk, Peynirli/Ispanaklı Börek, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1085 KKAL)', 'Tarhana/Toyga Çorba, Tavuk Haşlama/Taze Fasulye, Sade Pirinç Pilavı, Yaş Pasta, Çeyrek Ekmek, Su (848-1180 KKAL)'),
  ('2026-12-07', 'Sade Omlet, Patates Salatası, Zeytinli/Peynirli Açma, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (839 KKAL)', 'Mercimek/Düğün Çorba, Kuru Fasulye Yemeği/Mevsim Türlü, Şehriyeli Pirinç Pilavı, Yoğurt, Revani, Çeyrek Ekmek, Su (1116-1155 KKAL)'),
  ('2026-12-08', 'Haşlanmış Yumurta, Mevsim Sebzeleri Söğüş, Pankek + Bal + Tereyağ, Yöresel Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (691 KKAL)', 'Ezogelin/Sebze Çorba, Pepper Steak/Karnabahar Pane, Köri Soslu Makarna, Haydari, Çeyrek Ekmek, Su (1007-1097 KKAL)'),
  ('2026-12-09', 'Menemen, Patates Kızartması, Milföy Börek, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1113 KKAL)', 'Mantar/Şehriye Çorba, Kıymalı Çökertme Kebabı/Mücver, Sebzeli Bulgur Pilavı, Meyve Soslu Cup, Çeyrek Ekmek, Su (953-1402 KKAL)'),
  ('2026-12-10', 'Haşlanmış Yumurta, Salçalı Sosis, Sade Poğaça, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (927 KKAL)', 'Mercimek/Tarhana Çorba, Fırın Balık-Yeşil Salata/Bezelye Yemeği, Sade Pirinç Pilavı, Tahin Helvası, Çeyrek Ekmek, Su (881-1048 KKAL)'),
  ('2026-12-11', 'Kaşarlı Omlet, Haşlanmış Patates + Domates-Salatalık, Simit, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (957 KKAL)', 'Ezogelin/Brokoli Çorba, Hamburger/Tavuk Burger/Pırasa Yemeği, Fırın Patates, Ayran veya Meyve Suyu, Çeyrek Ekmek, Su (891-1185 KKAL)'),
  ('2026-12-12', 'Haşlanmış Yumurta, Acuka, Peynirli/Ispanaklı Börek, Krem Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (729 KKAL)', 'Mercimek/Havuç Çorba, Köri Soslu Tavuk/Sebze Kiş, Napoliten Soslu Makarna, Akdeniz Salata, Çeyrek Ekmek, Su (776-964 KKAL)'),
  ('2026-12-13', 'Sucuklu Omlet, Patates Kroket, Mozaik Kek, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (883 KKAL)', 'Ezogelin/Anadolu Çorba, Çiftlik Kebabı/Tavuk Rosto/Barbunya Yemeği, Mısırlı Pirinç Pilavı, Tarator, Çeyrek Ekmek, Su (900-1117 KKAL)'),
  ('2026-12-14', 'Haşlanmış Yumurta, Mevsim Sebzeleri Söğüş, Sade Poğaça + Reçel, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (738 KKAL)', 'Mercimek/Yayla Çorba, Tavuk Gökkuşağı/Biber Dolma (yoğurt ile), Salçalı Makarna, Karışık Salata, Çeyrek Ekmek, Su (827-952 KKAL)'),
  ('2026-12-15', 'Sade Omlet, Patates Kızartması, Milföy Börek, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1145 KKAL)', 'Ezogelin/Toyga Çorba, İzmir Köfte/Tavuk Sote/Brokoli Karnabahar Graten, Şehriyeli Pirinç Pilavı, Acılı Ezme, Çeyrek Ekmek, Su (876-971 KKAL)'),
  ('2026-12-16', 'Haşlanmış Yumurta, Sosis Kızartma, Simit, Yöresel Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (975 KKAL)', 'Mısır/Domates Çorba, Çıtır Tavuk/Ispanak Yemeği (yoğurt ile), Soslu Makarna, Kabak Tatlısı (tahin ve cevizli), Çeyrek Ekmek, Su (1064-1379 KKAL)'),
  ('2026-12-17', 'Peynirli Omlet, Patates Salatası, Karışık Pizza, Labne Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (959 KKAL)', 'Mercimek/Köylü Çorba, Izgara Köfte/Taze Fasulye Yemeği, Nohutlu Pirinç Pilavı, Ayran, Çeyrek Ekmek, Su (866-1008 KKAL)'),
  ('2026-12-18', 'Haşlanmış Yumurta, Karışık Kızartma, Dere Otlu Poğaça, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (955 KKAL)', 'Ezogelin/Düğün Çorba, Nohut Yemeği/Karnabahar Pane (yoğurt ile), Sade Bulgur Pilavı, Baklava (Cevizli), Turşu, Çeyrek Ekmek, Su (1174-1377 KKAL)'),
  ('2026-12-19', 'Sucuklu Omlet, Menemen (Yumurtasız), Peynirli/Ispanaklı Börek, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (954 KKAL)', 'Mantar/Tarhana Çorba, Tavuk Külbastı/Mücver, Erişte, Kuru Cacık, Çeyrek Ekmek, Su (800-1154 KKAL)'),
  ('2026-12-20', 'Haşlanmış Yumurta, Patates Kavurması, Pişi + Domates-Salatalık, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (832 KKAL)', 'Mercimek/Şehriye Çorba, Elbasan Tava (etli/tavuklu)/Pırasa Kavurma, Şehriyeli Pirinç Pilavı, Ayran, Çeyrek Ekmek, Su (950-1100 KKAL)'),
  ('2026-12-21', 'Kaşarlı Omlet, Salçalı Sosis, Zeytinli/Peynirli Açma, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1076 KKAL)', 'Ezogelin/Yayla Çorba, Tavuk Şinitzel/Mevsim Türlü, Salçalı Makarna, Yaş Pasta, Çeyrek Ekmek, Su (972-1357 KKAL)'),
  ('2026-12-22', 'Haşlanmış Yumurta, Patates Kızartması, Sade Kek, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1040 KKAL)', 'Domates/Toyga Çorba, Tas Kebabı/Tavuk Kavurma/Ispanak-Patates Graten, Şehriyeli Bulgur Pilavı, Pembe Sultan, Çeyrek Ekmek, Su (847-1300 KKAL)'),
  ('2026-12-23', 'Menemen, Acuka, Simit, Krem Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (691 KKAL)', 'Mercimek/Şehriye Çorba, Fırın Balık-Sebze Garnitür/Barbunya Yemeği, Şehriyeli Pirinç Pilavı, Karışık Salata, Tahin Helvası, Çeyrek Ekmek, Su (996-1139 KKAL)'),
  ('2026-12-24', 'Haşlanmış Yumurta + Domates-Salatalık, Patates Kroket, Peynirli/Ispanaklı Börek, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (905 KKAL)', 'Ezogelin/Brokoli Çorba, Rosto Köfte/Mantar Sote, Sebzeli Bulgur Pilavı, Acılı Ezme, Çeyrek Ekmek, Su (639-806 KKAL)'),
  ('2026-12-25', 'Sade Omlet, Tepsi Kumpir, Pankek + Sürülebilir Çikolata, Yöresel Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (977 KKAL)', 'Köylü/Tavuk Çorba, Kuru Fasulye Yemeği/Sebze Kiş, Sade Pirinç Pilavı, Yoğurt, Şekerpare, Çeyrek Ekmek, Su (1060-1078 KKAL)'),
  ('2026-12-26', 'Haşlanmış Yumurta, Mevsim Sebzeleri Söğüş, Sade Poğaça + Bal + Tereyağ, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (806 KKAL)', 'Mercimek/Tarhana Çorba, Tavuk Tantuni/Bezelye Yemeği, Fırın Makarna, Kısır, Çeyrek Ekmek, Su (1120-1406 KKAL)'),
  ('2026-12-27', 'Peynirli Omlet, Patates Salatası, Milföy Börek, Kaşar Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (906 KKAL)', 'Ezogelin/Anadolu Çorba, Orman Kebabı/Hardal Soslu Tavuk/Patlıcan Çullama, Nohutlu Pirinç Pilavı, Yeşil Salata, Çeyrek Ekmek, Su (846-928 KKAL)'),
  ('2026-12-28', 'Haşlanmış Yumurta, Sosis Kızartma, Dere Otlu Poğaça, Yöresel Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (963 KKAL)', 'Mercimek/Aşçıbaşı Çorba, Hamburger/Tavuk Burger/Mücver, Fırın Patates, Ayran veya Meyve Suyu, Çeyrek Ekmek, Su (782-1021 KKAL)'),
  ('2026-12-29', 'Sucuklu Omlet, Patates Kavurması, Pişi + Reçel, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1082 KKAL)', 'Ezogelin/Düğün Çorba, Nohut/Karnabahar-Brokoli Graten, Sade Bulgur Pilavı, Kadayıf (Cevizli), Turşu, Çeyrek Ekmek, Su (1174-1186 KKAL)'),
  ('2026-12-30', 'Haşlanmış Yumurta, Söğüş Sebze, Karışık Pizza, Labne Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (712 KKAL)', 'Tarhana/Dört Kaşık Çorba, Tavuk Fajita/Taze Fasulye, Yoğurtlu Makarna, Kaşık Salata, Çeyrek Ekmek, Su (672-874 KKAL)'),
  ('2026-12-31', 'Kaşarlı Omlet, Patates Kızartması, Peynirli/Ispanaklı Börek, Beyaz Peynir, Zeytin, Çeyrek Ekmek, Su, Çay (1331 KKAL)', 'Mercimek/Sebze Çorba, Kavurma (etli/tavuklu)/Şakşuka, Şehriyeli Pirinç Pilavı, Haydari, Çeyrek Ekmek, Su (961-1084 KKAL)');

INSERT INTO giris_cikis_log (ogrenci_id, ad_soyad, oda_no, islem_tipi, gec_giris, tarih) VALUES
  (2, 'Barış Manço', '204', 'GIRIS', FALSE, '2026-12-14 19:40:00'),
  (3, 'Cem Karaca', '305', 'GIRIS', FALSE, '2026-12-14 21:10:00'),
  (5, 'Neşet Ertaş', '412', 'GIRIS', FALSE, '2026-12-14 22:05:00'),
  (6, 'Kemal Sunal', '210', 'GIRIS', TRUE, '2026-12-14 23:15:00'),
  (4, 'Müslüm Gürses', '108', 'CIKIS', FALSE, '2026-12-15 00:10:00');

INSERT INTO izin_talepleri (ogrenci_id, ad_soyad, oda_no, baslangic_tarihi, bitis_tarihi, gidecegi_yer, durum) VALUES
  (6, 'Kemal Sunal', '210', '2026-12-14', '2026-12-17', 'İstanbul - Aile Ziyareti', 'ONAYLANDI'),
  (4, 'Müslüm Gürses', '108', '2026-12-08', '2026-12-10', 'Şanlıurfa - Aile Ziyareti', 'ONAYLANDI'),
  (3, 'Cem Karaca', '305', '2026-12-18', '2026-12-20', 'Ankara - Konser', 'BEKLIYOR');

INSERT INTO duyurular (baslik, icerik) VALUES
  ('Son Giriş Saati Hatırlatması', '23:00 sonrası girişler sistemde geç giriş olarak işlenir.'),
  ('Sıcak Su Bakımı', 'Yarın 14:00 - 16:00 arası tesisat bakımı yapılacaktır.');

INSERT INTO sikayetler (sikayet_edilen_id, sikayet_edilen_ad, oda_no, neden, baslatan_id, baslatan_ad, imza_sayisi, durum) VALUES
  (6, 'Kemal Sunal', '210', 'Gece 03:00''te odada yüksek sesle müzik dinleyip ışıkları açık bırakıyor.', 2, 'Barış Manço', 2, 'IMZA_TOPLANIYOR');

INSERT INTO sikayet_imzalari (sikayet_id, ogrenci_id) VALUES
  (1, 2),
  (1, 3);

INSERT INTO sosyal_alanlar (alan_adi, kapasite, aciklama, durum) VALUES
  ('Spor Salonu', 15, 'Ağırlık, koşu bandı ve kardiyo alanı', 'ACIK'),
  ('Masa Tenisi Salonu', 4, '2 adet profesyonel masa, raket ve top dahildir', 'ACIK'),
  ('Spa & Masaj Salonu', 2, 'Sınav haftası stresine özel Uzak Doğu ve klasik masaj seçenekleri', 'ACIK'),
  ('Parti Odası', 20, 'Doğum günü, ses sistemi ve projeksiyonlu etkinlik odası', 'ACIK'),
  ('Etüt Odası', 25, 'Sessiz çalışma, hızlı Wi-Fi ve prizli bireysel masalar', 'ACIK');

INSERT INTO randevular (ogrenci_id, ad_soyad, oda_no, alan_id, alan_adi, tarih, saat_dilimi, hizmet_detayi, durum) VALUES
  (4, 'Müslüm Gürses', '108', 3, 'Spa & Masaj Salonu', '2026-12-15', '18:00-19:00', 'Bali Masajı (Uzak Doğu)', 'AKTIF'),
  (3, 'Cem Karaca', '305', 4, 'Parti Odası', '2026-12-15', '20:00-21:00', NULL, 'AKTIF'),
  (5, 'Neşet Ertaş', '412', 5, 'Etüt Odası', '2026-12-15', '16:00-17:00', NULL, 'AKTIF'),
  (2, 'Barış Manço', '204', 1, 'Spor Salonu', '2026-12-11', '18:00-19:00', NULL, 'AKTIF'),
  (7, 'Ferdi Tayfur', '302', 1, 'Spor Salonu', '2026-12-12', '16:00-17:00', NULL, 'AKTIF'),
  (3, 'Cem Karaca', '305', 2, 'Masa Tenisi Salonu', '2026-12-10', '14:00-15:00', NULL, 'AKTIF'),
  (2, 'Barış Manço', '204', 3, 'Spa & Masaj Salonu', '2026-12-13', '20:00-21:00', 'Bali Masajı (Uzak Doğu)', 'AKTIF'),
  (7, 'Ferdi Tayfur', '302', 3, 'Spa & Masaj Salonu', '2026-12-14', '18:00-19:00', 'Tayland (Thai) Masajı (Uzak Doğu)', 'AKTIF'),
  (6, 'Kemal Sunal', '210', 5, 'Etüt Odası', '2026-12-09', '12:00-13:00', NULL, 'AKTIF');

INSERT INTO kantin_siparisleri (ogrenci_id, urun_id, urun_adi, fiyat, tarih) VALUES
  (2, 5, 'Karışık Tost', 40.00, DATE_SUB(NOW(), INTERVAL 26 DAY)),
  (3, 9, 'Patso', 31.00, DATE_SUB(NOW(), INTERVAL 24 DAY)),
  (4, 1, 'Patos', 45.00, DATE_SUB(NOW(), INTERVAL 22 DAY)),
  (5, 2, 'Kumru', 35.00, DATE_SUB(NOW(), INTERVAL 20 DAY)),
  (6, 5, 'Karışık Tost', 40.00, DATE_SUB(NOW(), INTERVAL 18 DAY)),
  (7, 6, 'Kettle', 450.00, DATE_SUB(NOW(), INTERVAL 16 DAY)),
  (2, 8, 'Avometre', 199.00, DATE_SUB(NOW(), INTERVAL 15 DAY)),
  (3, 5, 'Karışık Tost', 40.00, DATE_SUB(NOW(), INTERVAL 14 DAY)),
  (4, 9, 'Patso', 31.00, DATE_SUB(NOW(), INTERVAL 12 DAY)),
  (5, 1, 'Patos', 45.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
  (6, 4, 'Dur Tabelası', 250.00, DATE_SUB(NOW(), INTERVAL 9 DAY)),
  (7, 2, 'Kumru', 35.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
  (2, 3, '2023 Model Aşiret Paket Passat', 500.00, DATE_SUB(NOW(), INTERVAL 7 DAY)),
  (3, 5, 'Karışık Tost', 40.00, DATE_SUB(NOW(), INTERVAL 6 DAY)),
  (4, 6, 'Kettle', 450.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
  (5, 7, 'Peugeot Ön Far Sıfır Ayarında', 4500.00, DATE_SUB(NOW(), INTERVAL 4 DAY)),
  (6, 1, 'Patos', 45.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
  (7, 9, 'Patso', 31.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
  (2, 2, 'Kumru', 35.00, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO log_kayitlari (islem, detay) VALUES
  ('SISTEM_KURULUM', 'KYK Erkek Öğrenci Yurdu Otomasyonu veritabanı ve başlangıç verileri oluşturuldu.');
