# KYK Erkek Öğrenci Yurdu Otomasyonu

**Java 21**, **MySQL 8+ (JDBC)** ve yerleşik **`com.sun.net.httpserver.HttpServer`** altyapısı üzerine kurulmuş, harici web framework gerektirmeyen **Nesne Yönelimli (OOP)** tam yığın (Full-Stack) yurt yönetim sistemidir.

Öğrenciler ve yurt idaresi için ayrıştırılmış iki modern web portalı sunar: kantin alışverişinden çamaşırhane/kurutma takibine, aylık yemekhane takviminden sosyal alan & spa randevularına, turnike parmak izi giriş-çıkışından 3 imzalı şikayet sistemine ve aylık analiz raporlarına kadar tüm yurt operasyonlarını tek merkezden yönetir.

---

## İçindekiler

- [Teknoloji Yığını](#teknoloji-yığını)
- [OOP Mimarisi ve Proje Yapısı](#oop-mimarisi-ve-proje-yapısı)
- [Özellikler](#özellikler)
  - [Öğrenci Paneli](#öğrenci-paneli)
  - [İdare Paneli](#i̇dare-paneli)
- [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
- [Demo Giriş Bilgileri](#demo-giriş-bilgileri)
- [Temel REST API Uç Noktaları](#temel-rest-api-uç-noktaları)

---

## Teknoloji Yığını

| Katman | Teknoloji |
| :--- | :--- |
| **Backend & HTTP Sunucusu** | Java 21 (`com.sun.net.httpserver.HttpServer`) |
| **Veritabanı & Sürücü** | MySQL 8+ & `mysql-connector-j-8.4.0.jar` (JDBC) |
| **Frontend** | Vanilla HTML5, CSS3, JavaScript (ES6+ Fetch API) |
| **Yapılandırma** | `.env` dosyası (`DbHelper.java` üzerinden otomatik okunur) |

---

## OOP Mimarisi ve Proje Yapısı

### Klasör Yapısı

```text
kyk-yurt-otomasyonu/
├── src/                        # Java kaynak kodları (OOP modelleri, servis ve sunucu)
│   ├── Kullanici.java          # Soyut temel sınıf (Abstract Base Class)
│   ├── Ogrenci.java            # Kullanici alt sınıfı (Öğrenci rolü & yurttaMi durumu)
│   ├── Idareci.java            # Kullanici alt sınıfı (İdareci rolü)
│   ├── KantinUrunu.java        # Kantin ürün modeli
│   ├── KantinSiparisi.java     # Kantin sipariş/satın alma kaydı modeli
│   ├── CamasirMakinesi.java    # Çamaşır & kurutma makinesi modeli
│   ├── YemekTakvimi.java       # Aylık yemekhane takvimi modeli
│   ├── SosyalAlan.java         # Sosyal alanlar ve kapasite modeli
│   ├── Randevu.java            # Sosyal alan & Spa randevu modeli
│   ├── GirisCikis.java         # Turnike giriş-çıkış hareket modeli
│   ├── IzinTalebi.java         # Evci izin talebi modeli
│   ├── Duyuru.java             # Yurt duyurusu modeli
│   ├── Sikayet.java            # İmzalı şikayet modeli
│   ├── TeknikTalep.java        # Arıza / teknik destek talebi modeli
│   ├── Asansor.java            # Blok asansör durumu modeli
│   ├── LogKaydi.java           # Sistem denetim logu modeli
│   ├── DbHelper.java           # .env okuyucu, JDBC bağlantı yöneticisi ve JSON yardımcıları
│   ├── YurtManager.java        # İş mantığı, SQL sorguları ve transaction yönetimi
│   └── Main.java               # HTTP sunucusu, statik dosya sunumu ve REST API yönlendiricisi
├── public/                     # İstemci arayüz dosyaları
│   ├── index.html              # Giriş ekranı
│   ├── ogrenci.html            # Öğrenci portalı
│   ├── idare.html              # İdare paneli
│   ├── css/style.css           # Tema ve responsive arayüz stilleri
│   ├── js/                     # Panel etkileşim ve API betikleri (login.js, ogrenci.js, idare.js)
│   └── img/                    # Logo, desen ve kantin ürün görselleri
├── lib/
│   └── mysql-connector-j-8.4.0.jar
├── database.sql                # Veritabanı şeması ve örnek başlangıç verileri
├── .env.example                # Örnek ortam değişkenleri şablonu
├── .gitignore                  # Git tarafından yok sayılacak dosya/klasör kuralları
└── README.md
```

### Nesne Yönelimli Programlama (OOP) Tasarımı

- **Soyutlama (Abstraction) & Kalıtım (Inheritance):** `Kullanici` soyut sınıfı ortak kimlik, şifre, oda, rol, bakiye ve durum alanlarını kapsüller; `Ogrenci` ve `Idareci` sınıfları `Kullanici` sınıfından türetilir.
- **Çok Biçimlilik (Polymorphism):** `isIdareci()`, `getPanelYolu()`, `getYetkiAciklamasi()` ve `toJson()` metotları alt sınıflar tarafından rol bazlı olarak ezilir (override). `Ogrenci` sınıfı ek olarak öğrencinin yurtta olup olmadığını belirten `yurttaMi` bilgisini taşır.
- **Kapsülleme (Encapsulation) & Sorumluluk Ayrımı:** Her domain varlığı kendi model sınıfında `private` alanlar, getter/setter metotları ve `toJson()` serileştiricisiyle temsil edilir. Veritabanı işlemleri `DbHelper`, iş kuralları ve transaction bütünlüğü `YurtManager`, HTTP istek/yanıt yönlendirmesi ise `Main` sınıfında toplanır.

---

## Özellikler

### Öğrenci Paneli

- **Kantin & Bakiye Yönetimi:** Görselli ürün kataloğunda arama, bakiye ve stok kontrollü anlık satın alma, kişisel satın alma geçmişini görüntüleme ve banka simülasyonu üzerinden hızlı bakiye yükleme.
- **Çamaşırhane & Kurutma Takibi:** `25` adet yıkama (`M-1`–`M-25`) ve `10` adet kurutma (`K-1`–`K-10`) makinesinin anlık `BOS`/`DOLU` durumunu, kullanan oda bilgisini ve kalan süreyi izleme, boş makineleri başlatma.
- **Aylık Yemekhane Takvimi:** Günün kahvaltı ve akşam yemeği menüsünü, kalori bilgilerini ve tüm aya ait yemekhane takvimini görüntüleme; ekranın alt kısmında sabit "Günün Menüsü" bilgi bandı.
- **Sosyal Alanlar & Spa Randevu:** Spor Salonu, Masa Tenisi Salonu, **Spa & Masaj Salonu** (Uzak Doğu ve klasik masaj seçenekleri), Parti Odası ve Etüt Odası için tarih/saat dilimi ve kapasite kontrollü randevu oluşturma veya iptal etme.
- **Turnike Giriş-Çıkış (Parmak İzi):** Tek tıkla parmak izi okutarak yurda giriş/çıkış yapma, üst barda anlık `Yurtta` / `Dışarıda` durum rozeti takibi ve `23:00–06:00` arası girişlerde otomatik geç giriş kaydı.
- **İmzalı Şikayet Sistemi:** Oda/öğrenci hakkında şikayet başlatma, aktif şikayetlere dijital imza verme. Şikayet `3` imzaya ulaştığında durumu otomatik olarak `IDAREYE_ILETILDI` aşamasına taşınır.
- **İzin Talebi (Evci), Teknik Destek, Asansör & Duyurular:** Tarih aralığı belirterek evci izni talep etme, oda bazlı teknik arıza bildirimi açma, blok asansörlerinin çalışma durumunu ve güncel yurt duyurularını takip etme.

### İdare Paneli

- **Canlı Özet Kartları:** Aktif çamaşır makinesi sayısı, bekleyen teknik talep, toplam kantin ürünü ve toplam kantin cirosunu tek bakışta izleme.
- **Yurt Mevcudu & Turnike Takibi:** Yurtta bulunan / dışarıda olan öğrenci dağılımını ve geç giriş kayıtları dahil tüm turnike hareketlerini takip etme.
- **Öğrenci, İzin & Şikayet Yönetimi:** Yeni öğrenci kaydı oluşturma, TC/ID ile bakiye yükleme, evci izinlerini onaylama/reddetme, 3 imzaya ulaşan şikayetleri sonuçlandırma ve disiplin gerekçesiyle öğrencinin yurttan ilişiğini kesme.
- **Kantin, Asansör, Sosyal Alan & Yemekhane Yönetimi:** Ürün ekleme/silme ve tüm satışları görüntüleme; asansör arıza durumlarını güncelleme; sosyal alanları `ACIK`/`BAKIMDA` moduna alma ve randevuları yönetme; günün menüsünü ve aylık yemekhane takvimini güncelleme.
- **Duyuru & Teknik Talep Yönetimi:** Yurt duyuruları yayınlama/silme ve öğrencilerden gelen teknik arıza taleplerini çözüldü olarak işaretleme.
- **Aylık Rapor & Analiz:** Son 30 güne ait kantin cirosu, en çok satan ürünler, öğrenci kayıt/ayrılış hareketleri, giriş-çıkış istatistikleri ve sosyal alan kullanım yoğunluğu raporları.
- **Sistem Logları:** Tüm kritik işlemlerin tarih ve saat damgalı denetim kaydı (`log_kayitlari`).

---

## Kurulum ve Çalıştırma

### Gereksinimler

- **Java Development Kit (JDK):** 17 veya üzeri (Java 21 önerilir)
- **MySQL Server:** 8.0 veya üzeri

### 1. Projeyi Klonlayın

```bash
git clone <repo-url>
cd kyk-yurt-otomasyonu
```

### 2. Veritabanını Oluşturun

`database.sql` dosyası `kyk_db` veritabanını, tüm tabloları ve örnek başlangıç verilerini oluşturur:

```bash
mysql -u root -p < database.sql
```

*(Alternatif olarak MySQL Workbench veya phpMyAdmin üzerinden `database.sql` dosyasını içe aktarabilirsiniz.)*

### 3. Ortam Değişkenlerini (`.env`) Ayarlayın

Örnek yapılandırma dosyasını kopyalayın ve kendi MySQL şifrenizi yazın:

```bash
# Windows (PowerShell)
Copy-Item .env.example .env

# macOS / Linux
cp .env.example .env
```

`.env` içeriğini kendi ortamınıza göre düzenleyin:

```env
DB_HOST=127.0.0.1
DB_PORT=3306
DB_USER=root
DB_PASSWORD=BURAYA_SIFRENIZI_YAZIN
DB_NAME=kyk_db
PORT=3000
```

### 4. Derleyin

**Windows (PowerShell / CMD):**

```powershell
mkdir -Force bin
javac -encoding UTF-8 -d bin -cp "lib/*" src/*.java
```

**macOS / Linux:**

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin -cp "lib/*" src/*.java
```

### 5. Uygulamayı Başlatın

**Windows (PowerShell / CMD):**

```powershell
java -cp "bin;lib/*" Main
```

**macOS / Linux:**

```bash
java -cp "bin:lib/*" Main
```

Sunucu başladığında tarayıcınızdan aşağıdaki adrese gidin:

```text
http://localhost:3000
```

---

## Demo Giriş Bilgileri

Veritabanı kurulumundan sonra giriş ekranındaki **Tek Tıkla Doldur** butonlarını veya aşağıdaki bilgileri kullanabilirsiniz:

| Rol | TC Kimlik No | Şifre | Ad Soyad |
| :--- | :--- | :--- | :--- |
| **İdareci** | `11111111111` | `1234` | Şener Şen (Yurt Müdürü) |
| **Öğrenci** | `22222222222` | `1234` | Barış Manço (Oda 204) |

---

## Temel REST API Uç Noktaları

| Modül | Yöntem & Yol | Açıklama |
| :--- | :--- | :--- |
| **Kimlik Doğrulama** | `POST /api/login` | TC Kimlik No ve şifre ile giriş |
| **Kantin & Bakiye** | `GET/POST/DELETE /api/kantin`, `POST /api/kantin/satin-al`, `POST /api/bakiye/yukle`, `POST /api/bakiye/banka-yukle`, `GET /api/siparisler` | Ürün CRUD, satın alma, bakiye yükleme ve sipariş geçmişi |
| **Çamaşırhane** | `GET /api/camasir`, `POST /api/camasir/baslat` | Yıkama/kurutma makinelerini listeleme ve başlatma |
| **Yemekhane** | `GET /api/menu`, `POST /api/menu`, `GET /api/yemekhane/takvim`, `POST /api/yemekhane/guncelle` | Günün menüsü ve aylık yemekhane takvimi |
| **Sosyal Alan & Spa** | `GET /api/sosyal-alanlar`, `PUT /api/sosyal-alanlar/{id}`, `GET/POST /api/randevular`, `DELETE /api/randevular/{id}` | Alan durum yönetimi ve kapasite kontrollü randevu |
| **Turnike & İzin** | `GET /api/yoklama/ozet`, `POST /api/yoklama/turnike`, `GET/POST /api/izinler`, `PUT /api/izinler/{id}` | Parmak izi giriş-çıkış, yurt mevcudu ve evci izinleri |
| **Şikayet & Teknik** | `GET/POST /api/sikayetler`, `POST /api/sikayetler/{id}/imzala`, `PUT /api/sikayetler/{id}/durum`, `GET/POST /api/talepler`, `PUT /api/talepler/{id}/coz` | 3 imzalı şikayet akışı ve teknik arıza takibi |
| **İdare, Rapor & Log** | `GET/POST /api/ogrenciler`, `POST /api/ogrenciler/{id}/at`, `GET/POST/DELETE /api/duyurular`, `GET/PUT /api/asansorler`, `GET /api/rapor/aylik`, `GET /api/loglar` | Öğrenci/duyuru/asansör yönetimi, aylık analiz raporu ve sistem logları |
