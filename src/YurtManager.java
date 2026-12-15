import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class YurtManager {

    public static class ApiException extends RuntimeException {
        private final int statusCode;

        public ApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }

        public int getStatusCode() {
            return statusCode;
        }
    }

    public Kullanici girisYap(String tcNo, String sifre) throws SQLException {
        if (tcNo == null || tcNo.isBlank() || sifre == null || sifre.isBlank()) {
            throw new ApiException(400, "TC Kimlik No ve şifre zorunludur");
        }
        String cleanTc = tcNo.trim();
        String cleanPass = sifre.trim();

        String sql = "SELECT id, tc_no, sifre, ad_soyad, oda_no, rol, bakiye, yurtta_mi, durum, atilma_nedeni FROM kullanicilar WHERE tc_no = ? AND sifre = ?";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cleanTc);
            ps.setString(2, cleanPass);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ApiException(401, "TC Kimlik No veya şifre hatalı");
                }
                int id = rs.getInt("id");
                String tc = rs.getString("tc_no");
                String pass = rs.getString("sifre");
                String adSoyad = rs.getString("ad_soyad");
                String odaNo = rs.getString("oda_no");
                String rol = rs.getString("rol");
                BigDecimal bakiye = rs.getBigDecimal("bakiye");
                boolean yurttaMi = rs.getBoolean("yurtta_mi");
                String durum = rs.getString("durum");
                String atilmaNedeni = rs.getString("atilma_nedeni");

                if ("ATILDI".equalsIgnoreCase(durum)) {
                    String reason = (atilmaNedeni != null && !atilmaNedeni.isBlank())
                        ? atilmaNedeni
                        : "Yurt disiplin kuralları ihlali";
                    throw new ApiException(403, "Yurttan ilişiğiniz kesilmiştir. Neden: " + reason);
                }

                Kullanici kullanici = "IDARE".equalsIgnoreCase(rol)
                    ? new Idareci(id, tc, pass, adSoyad, odaNo, bakiye)
                    : new Ogrenci(id, tc, pass, adSoyad, odaNo, bakiye, yurttaMi, durum, atilmaNedeni);

                DbHelper.logEkle(conn, "GIRIS", adSoyad + " (" + kullanici.getRol() + ") sisteme giriş yaptı.");
                return kullanici;
            }
        }
    }

    public List<KantinUrunu> getKantinUrunleri() throws SQLException {
        String sql = "SELECT id, isim, fiyat, stok, gorsel_url FROM kantin_urunleri ORDER BY id ASC";
        List<KantinUrunu> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KantinUrunu(
                    rs.getInt("id"),
                    rs.getString("isim"),
                    rs.getBigDecimal("fiyat"),
                    rs.getInt("stok"),
                    rs.getString("gorsel_url")
                ));
            }
        }
        return list;
    }

    public KantinUrunu kantinUrunEkle(String isim, BigDecimal fiyat, int stok, String gorselUrl) throws SQLException {
        if (isim == null || isim.isBlank()) {
            throw new ApiException(400, "Ürün ismi zorunludur");
        }
        if (fiyat == null || fiyat.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(400, "Geçerli bir fiyat zorunludur");
        }
        if (stok < 0) {
            throw new ApiException(400, "Stok 0 veya pozitif olmalıdır");
        }

        String cleanName = isim.trim();
        String cleanUrl = (gorselUrl != null && !gorselUrl.isBlank()) ? gorselUrl.trim() : null;

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId;
                String insertSql = "INSERT INTO kantin_urunleri (isim, fiyat, stok, gorsel_url) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, cleanName);
                    ps.setBigDecimal(2, fiyat);
                    ps.setInt(3, stok);
                    ps.setString(4, cleanUrl);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        newId = keys.getInt(1);
                    }
                }

                String detay = String.format(Locale.US, "Kantine '%s' eklendi (Fiyat: %.2f TL, Stok: %d)", cleanName, fiyat, stok);
                DbHelper.logEkle(conn, "KANTIN_URUN_EKLE", detay);
                conn.commit();

                return new KantinUrunu(newId, cleanName, fiyat, stok, cleanUrl);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean kantinUrunSil(int id) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir ürün id zorunludur");
        }
        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String isim = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT isim FROM kantin_urunleri WHERE id = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            isim = rs.getString("isim");
                        }
                    }
                }
                if (isim == null) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kantin_urunleri WHERE id = ?")) {
                    ps.setInt(1, id);
                    int affected = ps.executeUpdate();
                    if (affected == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                DbHelper.logEkle(conn, "KANTIN_URUN_SIL", "Kantinden #" + id + " (" + isim + ") ürünü silindi.");
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void suresiDolanMakineleriBosalt(Connection conn) throws SQLException {
        String sql = "UPDATE camasir_makineleri " +
                     "SET durum = 'BOS', kullanan_ad = NULL, oda_no = NULL, bitis_zamani = NULL " +
                     "WHERE durum = 'DOLU' AND bitis_zamani IS NOT NULL AND bitis_zamani <= NOW()";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    public List<CamasirMakinesi> getCamasirMakineleri() throws SQLException {
        String sql = "SELECT id, makine_no, makine_tipi, durum, kullanan_ad, oda_no, bitis_zamani FROM camasir_makineleri ORDER BY id ASC";
        List<CamasirMakinesi> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection()) {
            suresiDolanMakineleriBosalt(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CamasirMakinesi(
                        rs.getInt("id"),
                        rs.getString("makine_no"),
                        rs.getString("makine_tipi"),
                        rs.getString("durum"),
                        rs.getString("kullanan_ad"),
                        rs.getString("oda_no"),
                        rs.getTimestamp("bitis_zamani")
                    ));
                }
            }
        }
        return list;
    }

    public CamasirMakinesi camasirBaslat(Integer makineId, String makineNo, String kullananAd, String odaNo, int sureDakika)
            throws SQLException {
        if ((makineId == null || makineId <= 0) && (makineNo == null || makineNo.isBlank())) {
            throw new ApiException(400, "makine_id veya makine_no zorunludur");
        }
        if (kullananAd == null || kullananAd.isBlank()) {
            throw new ApiException(400, "kullanan_ad zorunludur");
        }
        if (odaNo == null || odaNo.isBlank()) {
            throw new ApiException(400, "oda_no zorunludur");
        }
        if (sureDakika < 1 || sureDakika > 240) {
            throw new ApiException(400, "sure_dakika 1 ile 240 arasında olmalıdır");
        }

        String cleanUser = kullananAd.trim();
        String cleanOda = odaNo.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                suresiDolanMakineleriBosalt(conn);

                int resolvedId;
                String resolvedNo;
                String resolvedTip;
                String durum;
                String selSql = (makineId != null && makineId > 0)
                    ? "SELECT id, makine_no, makine_tipi, durum FROM camasir_makineleri WHERE id = ? FOR UPDATE"
                    : "SELECT id, makine_no, makine_tipi, durum FROM camasir_makineleri WHERE makine_no = ? FOR UPDATE";

                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    if (makineId != null && makineId > 0) {
                        ps.setInt(1, makineId);
                    } else {
                        ps.setString(1, makineNo.trim());
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Çamaşır makinesi bulunamadı");
                        }
                        resolvedId = rs.getInt("id");
                        resolvedNo = rs.getString("makine_no");
                        resolvedTip = rs.getString("makine_tipi");
                        durum = rs.getString("durum");
                    }
                }

                if ("DOLU".equalsIgnoreCase(durum)) {
                    conn.rollback();
                    throw new ApiException(409, resolvedNo + " makinesi şu anda dolu");
                }

                String updSql = "UPDATE camasir_makineleri " +
                                "SET durum = 'DOLU', kullanan_ad = ?, oda_no = ?, bitis_zamani = DATE_ADD(NOW(), INTERVAL ? MINUTE) " +
                                "WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                    ps.setString(1, cleanUser);
                    ps.setString(2, cleanOda);
                    ps.setInt(3, sureDakika);
                    ps.setInt(4, resolvedId);
                    ps.executeUpdate();
                }

                Timestamp bitis = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT bitis_zamani FROM camasir_makineleri WHERE id = ?")) {
                    ps.setInt(1, resolvedId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            bitis = rs.getTimestamp("bitis_zamani");
                        }
                    }
                }

                String detay = resolvedNo + " (" + resolvedTip + ") makinesi " + cleanUser + " (Oda " + cleanOda + ") tarafından " + sureDakika + " dk başlatıldı.";
                DbHelper.logEkle(conn, "CAMASIR_BASLAT", detay);
                conn.commit();

                return new CamasirMakinesi(resolvedId, resolvedNo, resolvedTip, "DOLU", cleanUser, cleanOda, bitis);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<TeknikTalep> getTeknikTalepler(Integer ogrenciId) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT t.id, t.ogrenci_id, k.ad_soyad AS ogrenci_ad, t.oda_no, t.kategori, t.aciklama, t.durum, t.tarih " +
            "FROM teknik_talepler t INNER JOIN kullanicilar k ON k.id = t.ogrenci_id "
        );
        if (ogrenciId != null && ogrenciId > 0) {
            sql.append("WHERE t.ogrenci_id = ? ");
        }
        sql.append("ORDER BY FIELD(t.durum, 'BEKLIYOR', 'COZULDU'), t.tarih DESC, t.id DESC");

        List<TeknikTalep> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (ogrenciId != null && ogrenciId > 0) {
                ps.setInt(1, ogrenciId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TeknikTalep(
                        rs.getInt("id"),
                        rs.getInt("ogrenci_id"),
                        rs.getString("ogrenci_ad"),
                        rs.getString("oda_no"),
                        rs.getString("kategori"),
                        rs.getString("aciklama"),
                        rs.getString("durum"),
                        rs.getTimestamp("tarih")
                    ));
                }
            }
        }
        return list;
    }

    public TeknikTalep teknikTalepOlustur(Integer ogrenciId, String odaNo, String kategori, String aciklama)
            throws SQLException {
        if (ogrenciId == null || ogrenciId <= 0) {
            throw new ApiException(400, "Geçerli bir ogrenci_id zorunludur");
        }
        if (kategori == null || kategori.isBlank()) {
            throw new ApiException(400, "kategori zorunludur");
        }
        if (aciklama == null || aciklama.isBlank()) {
            throw new ApiException(400, "aciklama zorunludur");
        }

        String cleanKat = kategori.trim();
        String cleanAciklama = aciklama.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String ogrenciAd;
                String kayitliOda;
                String userSql = "SELECT ad_soyad, oda_no FROM kullanicilar WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(userSql)) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Öğrenci bulunamadı");
                        }
                        ogrenciAd = rs.getString("ad_soyad");
                        kayitliOda = rs.getString("oda_no");
                    }
                }

                String resolvedOda = (odaNo != null && !odaNo.isBlank()) ? odaNo.trim() : kayitliOda;
                if (resolvedOda == null || resolvedOda.isBlank()) {
                    conn.rollback();
                    throw new ApiException(400, "oda_no zorunludur");
                }

                int talepId;
                String insertSql = "INSERT INTO teknik_talepler (ogrenci_id, oda_no, kategori, aciklama, durum) " +
                                   "VALUES (?, ?, ?, ?, 'BEKLIYOR')";
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, ogrenciId);
                    ps.setString(2, resolvedOda);
                    ps.setString(3, cleanKat);
                    ps.setString(4, cleanAciklama);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        talepId = keys.getInt(1);
                    }
                }

                Timestamp tarih = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT tarih FROM teknik_talepler WHERE id = ?")) {
                    ps.setInt(1, talepId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tarih = rs.getTimestamp("tarih");
                        }
                    }
                }

                String detay = "Oda " + resolvedOda + " için #" + talepId + " teknik talep açıldı (" + cleanKat + ").";
                DbHelper.logEkle(conn, "TEKNIK_TALEP_OLUSTUR", detay);
                conn.commit();

                return new TeknikTalep(talepId, ogrenciId, ogrenciAd, resolvedOda, cleanKat, cleanAciklama, "BEKLIYOR", tarih);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public TeknikTalep teknikTalepCoz(int talepId) throws SQLException {
        if (talepId <= 0) {
            throw new ApiException(400, "Geçerli bir talep id zorunludur");
        }
        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TeknikTalep existing = null;
                String selSql = "SELECT t.id, t.ogrenci_id, k.ad_soyad AS ogrenci_ad, t.oda_no, t.kategori, t.aciklama, t.tarih " +
                                "FROM teknik_talepler t INNER JOIN kullanicilar k ON k.id = t.ogrenci_id WHERE t.id = ?";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, talepId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existing = new TeknikTalep(
                                rs.getInt("id"),
                                rs.getInt("ogrenci_id"),
                                rs.getString("ogrenci_ad"),
                                rs.getString("oda_no"),
                                rs.getString("kategori"),
                                rs.getString("aciklama"),
                                "COZULDU",
                                rs.getTimestamp("tarih")
                            );
                        }
                    }
                }
                if (existing == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE teknik_talepler SET durum = 'COZULDU' WHERE id = ?")) {
                    ps.setInt(1, talepId);
                    ps.executeUpdate();
                }

                String detay = "#" + talepId + " numaralı teknik talep (Oda " + existing.getOdaNo() + ") çözüldü olarak işaretlendi.";
                DbHelper.logEkle(conn, "TEKNIK_TALEP_COZ", detay);
                conn.commit();
                return existing;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String getGununMenusuJson() throws SQLException {
        String sql = "SELECT id, menu_icerigi, guncelleme_tarihi FROM gunun_menusu ORDER BY id DESC LIMIT 1";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return menuJson(
                    rs.getInt("id"),
                    rs.getString("menu_icerigi"),
                    rs.getTimestamp("guncelleme_tarihi")
                );
            }
        }
        return "{\"id\":0,\"menu_icerigi\":\"\",\"guncelleme_tarihi\":null}";
    }

    public String gununMenusuGuncelle(String menuIcerigi) throws SQLException {
        if (menuIcerigi == null || menuIcerigi.isBlank()) {
            throw new ApiException(400, "menu_icerigi zorunludur");
        }
        String cleanMenu = menuIcerigi.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer latestId = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM gunun_menusu ORDER BY id DESC LIMIT 1");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        latestId = rs.getInt("id");
                    }
                }

                int targetId;
                if (latestId != null) {
                    targetId = latestId;
                    try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE gunun_menusu SET menu_icerigi = ?, guncelleme_tarihi = CURRENT_TIMESTAMP WHERE id = ?"
                    )) {
                        ps.setString(1, cleanMenu);
                        ps.setInt(2, targetId);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO gunun_menusu (menu_icerigi) VALUES (?)",
                        Statement.RETURN_GENERATED_KEYS
                    )) {
                        ps.setString(1, cleanMenu);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            targetId = keys.getInt(1);
                        }
                    }
                }

                Timestamp ts = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT guncelleme_tarihi FROM gunun_menusu WHERE id = ?")) {
                    ps.setInt(1, targetId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ts = rs.getTimestamp("guncelleme_tarihi");
                        }
                    }
                }

                DbHelper.logEkle(conn, "MENU_GUNCELLE", "Günün menüsü güncellendi: " + cleanMenu);
                conn.commit();
                return menuJson(targetId, cleanMenu, ts);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Ogrenci> getOgrenciler() throws SQLException {
        String sql = "SELECT id, tc_no, sifre, ad_soyad, oda_no, bakiye, yurtta_mi, durum, atilma_nedeni " +
                     "FROM kullanicilar WHERE rol = 'OGRENCI' ORDER BY FIELD(durum, 'AKTIF', 'ATILDI'), id ASC";
        List<Ogrenci> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Ogrenci(
                    rs.getInt("id"),
                    rs.getString("tc_no"),
                    rs.getString("sifre"),
                    rs.getString("ad_soyad"),
                    rs.getString("oda_no"),
                    rs.getBigDecimal("bakiye"),
                    rs.getBoolean("yurtta_mi"),
                    rs.getString("durum"),
                    rs.getString("atilma_nedeni")
                ));
            }
        }
        return list;
    }

    public String kantinSatinAl(Integer ogrenciId, Integer urunId) throws SQLException {
        if (ogrenciId == null || ogrenciId <= 0 || urunId == null || urunId <= 0) {
            throw new ApiException(400, "Geçerli ogrenciId ve urunId zorunludur");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String ogrenciAd;
                String odaNo;
                BigDecimal bakiye;
                String userSql = "SELECT ad_soyad, oda_no, bakiye FROM kullanicilar WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(userSql)) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Öğrenci bulunamadı");
                        }
                        ogrenciAd = rs.getString("ad_soyad");
                        odaNo = rs.getString("oda_no");
                        bakiye = rs.getBigDecimal("bakiye");
                        if (bakiye == null) bakiye = BigDecimal.ZERO;
                    }
                }

                String urunAdi;
                BigDecimal fiyat;
                int stok;
                String prodSql = "SELECT isim, fiyat, stok FROM kantin_urunleri WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(prodSql)) {
                    ps.setInt(1, urunId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Kantin ürünü bulunamadı");
                        }
                        urunAdi = rs.getString("isim");
                        fiyat = rs.getBigDecimal("fiyat");
                        stok = rs.getInt("stok");
                    }
                }

                if (stok <= 0) {
                    conn.rollback();
                    throw new ApiException(400, "Ürün stoğu tükendi: " + urunAdi);
                }
                if (bakiye.compareTo(fiyat) < 0) {
                    conn.rollback();
                    throw new ApiException(
                        400,
                        "Yetersiz bakiye! Mevcut bakiye: " + DbHelper.formatDecimal(bakiye)
                            + " TL, ürün fiyatı: " + DbHelper.formatDecimal(fiyat) + " TL"
                    );
                }

                BigDecimal yeniBakiye = bakiye.subtract(fiyat);
                int yeniStok = stok - 1;

                try (PreparedStatement ps = conn.prepareStatement("UPDATE kullanicilar SET bakiye = ? WHERE id = ?")) {
                    ps.setBigDecimal(1, yeniBakiye);
                    ps.setInt(2, ogrenciId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE kantin_urunleri SET stok = ? WHERE id = ?")) {
                    ps.setInt(1, yeniStok);
                    ps.setInt(2, urunId);
                    ps.executeUpdate();
                }

                int siparisId;
                String insOrder = "INSERT INTO kantin_siparisleri (ogrenci_id, urun_id, urun_adi, fiyat) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, ogrenciId);
                    ps.setInt(2, urunId);
                    ps.setString(3, urunAdi);
                    ps.setBigDecimal(4, fiyat);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        siparisId = keys.getInt(1);
                    }
                }

                String detay = String.format(
                    Locale.US,
                    "%s (Oda %s) '%s' satın aldı (%.2f TL). Kalan bakiye: %.2f TL",
                    ogrenciAd, odaNo != null ? odaNo : "-", urunAdi, fiyat, yeniBakiye
                );
                DbHelper.logEkle(conn, "KANTIN_SATIN_AL", detay);
                conn.commit();

                return "{"
                    + "\"siparis_id\":" + siparisId + ","
                    + "\"ogrenci_id\":" + ogrenciId + ","
                    + "\"urun_id\":" + urunId + ","
                    + "\"urun_adi\":" + DbHelper.quoteJson(urunAdi) + ","
                    + "\"fiyat\":" + DbHelper.formatDecimal(fiyat) + ","
                    + "\"yeni_bakiye\":" + DbHelper.formatDecimal(yeniBakiye) + ","
                    + "\"bakiye\":" + DbHelper.formatDecimal(yeniBakiye) + ","
                    + "\"yeni_stok\":" + yeniStok + ","
                    + "\"stok\":" + yeniStok
                    + "}";
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<KantinSiparisi> getSiparisler(Integer ogrenciId) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT s.id, s.ogrenci_id, k.ad_soyad AS ogrenci_ad, k.oda_no, s.urun_id, s.urun_adi, s.fiyat, s.tarih " +
            "FROM kantin_siparisleri s INNER JOIN kullanicilar k ON k.id = s.ogrenci_id "
        );
        if (ogrenciId != null && ogrenciId > 0) {
            sql.append("WHERE s.ogrenci_id = ? ");
        }
        sql.append("ORDER BY s.tarih DESC, s.id DESC");

        List<KantinSiparisi> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (ogrenciId != null && ogrenciId > 0) {
                ps.setInt(1, ogrenciId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int uId = rs.getInt("urun_id");
                    Integer urunIdObj = rs.wasNull() ? null : uId;
                    list.add(new KantinSiparisi(
                        rs.getInt("id"),
                        rs.getInt("ogrenci_id"),
                        rs.getString("ogrenci_ad"),
                        rs.getString("oda_no"),
                        urunIdObj,
                        rs.getString("urun_adi"),
                        rs.getBigDecimal("fiyat"),
                        rs.getTimestamp("tarih")
                    ));
                }
            }
        }
        return list;
    }

    public String bakiyeYukle(Integer ogrenciId, String tcNo, BigDecimal tutar) throws SQLException {
        if ((ogrenciId == null || ogrenciId <= 0) && (tcNo == null || tcNo.isBlank())) {
            throw new ApiException(400, "ogrenciId veya tcNo zorunludur");
        }
        if (tutar == null || tutar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(400, "Yüklenecek tutar 0'dan büyük olmalıdır");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int resolvedId;
                String resolvedTc;
                String adSoyad;
                String odaNo;
                BigDecimal mevcutBakiye;

                String selSql = (ogrenciId != null && ogrenciId > 0)
                    ? "SELECT id, tc_no, ad_soyad, oda_no, bakiye FROM kullanicilar WHERE id = ? FOR UPDATE"
                    : "SELECT id, tc_no, ad_soyad, oda_no, bakiye FROM kullanicilar WHERE tc_no = ? FOR UPDATE";

                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    if (ogrenciId != null && ogrenciId > 0) {
                        ps.setInt(1, ogrenciId);
                    } else {
                        ps.setString(1, tcNo.trim());
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Öğrenci bulunamadı");
                        }
                        resolvedId = rs.getInt("id");
                        resolvedTc = rs.getString("tc_no");
                        adSoyad = rs.getString("ad_soyad");
                        odaNo = rs.getString("oda_no");
                        mevcutBakiye = rs.getBigDecimal("bakiye");
                        if (mevcutBakiye == null) mevcutBakiye = BigDecimal.ZERO;
                    }
                }

                BigDecimal yeniBakiye = mevcutBakiye.add(tutar);
                try (PreparedStatement ps = conn.prepareStatement("UPDATE kullanicilar SET bakiye = ? WHERE id = ?")) {
                    ps.setBigDecimal(1, yeniBakiye);
                    ps.setInt(2, resolvedId);
                    ps.executeUpdate();
                }

                String detay = String.format(
                    Locale.US,
                    "%s (TC: %s) hesabına %.2f TL bakiye yüklendi. Yeni bakiye: %.2f TL",
                    adSoyad, resolvedTc, tutar, yeniBakiye
                );
                DbHelper.logEkle(conn, "BAKIYE_YUKLE", detay);
                conn.commit();

                return "{"
                    + "\"id\":" + resolvedId + ","
                    + "\"tc_no\":" + DbHelper.quoteJson(resolvedTc) + ","
                    + "\"ad_soyad\":" + DbHelper.quoteJson(adSoyad) + ","
                    + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
                    + "\"yuklenen_tutar\":" + DbHelper.formatDecimal(tutar) + ","
                    + "\"yeni_bakiye\":" + DbHelper.formatDecimal(yeniBakiye) + ","
                    + "\"bakiye\":" + DbHelper.formatDecimal(yeniBakiye)
                    + "}";
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String bankadanBakiyeYukle(Integer ogrenciId, BigDecimal tutar) throws SQLException {
        if (ogrenciId == null || ogrenciId <= 0) {
            throw new ApiException(400, "Geçerli bir ogrenciId zorunludur");
        }
        if (tutar == null || tutar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(400, "Yüklenecek tutar 0'dan büyük olmalıdır");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String adSoyad;
                String tcNo;
                BigDecimal mevcutBakiye;

                String selSql = "SELECT tc_no, ad_soyad, bakiye FROM kullanicilar WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Öğrenci bulunamadı");
                        }
                        tcNo = rs.getString("tc_no");
                        adSoyad = rs.getString("ad_soyad");
                        mevcutBakiye = rs.getBigDecimal("bakiye");
                        if (mevcutBakiye == null) mevcutBakiye = BigDecimal.ZERO;
                    }
                }

                BigDecimal yeniBakiye = mevcutBakiye.add(tutar);
                try (PreparedStatement ps = conn.prepareStatement("UPDATE kullanicilar SET bakiye = ? WHERE id = ?")) {
                    ps.setBigDecimal(1, yeniBakiye);
                    ps.setInt(2, ogrenciId);
                    ps.executeUpdate();
                }

                String detay = String.format(
                    Locale.US,
                    "%s (TC: %s) banka kartı ile %.2f TL yükledi. Güncel bakiye: %.2f TL",
                    adSoyad, tcNo, tutar, yeniBakiye
                );
                DbHelper.logEkle(conn, "Bankadan Bakiye Yükleme", detay);
                conn.commit();

                return "{"
                    + "\"id\":" + ogrenciId + ","
                    + "\"ad_soyad\":" + DbHelper.quoteJson(adSoyad) + ","
                    + "\"yuklenen_tutar\":" + DbHelper.formatDecimal(tutar) + ","
                    + "\"yeni_bakiye\":" + DbHelper.formatDecimal(yeniBakiye) + ","
                    + "\"bakiye\":" + DbHelper.formatDecimal(yeniBakiye)
                    + "}";
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<YemekTakvimi> getYemekhaneTakvimi() throws SQLException {
        String sql = "SELECT id, DATE_FORMAT(tarih, '%Y-%m-%d') AS tarih_str, kahvalti, aksam_yemegi " +
                     "FROM yemekhane_takvimi ORDER BY tarih ASC";
        List<YemekTakvimi> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new YemekTakvimi(
                    rs.getInt("id"),
                    rs.getString("tarih_str"),
                    rs.getString("kahvalti"),
                    rs.getString("aksam_yemegi")
                ));
            }
        }
        return list;
    }

    public YemekTakvimi yemekhaneGuncelle(String tarih, String kahvalti, String aksamYemegi) throws SQLException {
        if (tarih == null || !tarih.trim().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new ApiException(400, "Geçerli bir tarih (YYYY-MM-DD) zorunludur");
        }
        if (kahvalti == null || kahvalti.isBlank()) {
            throw new ApiException(400, "Kahvaltı menüsü boş olamaz");
        }
        if (aksamYemegi == null || aksamYemegi.isBlank()) {
            throw new ApiException(400, "Akşam yemeği menüsü boş olamaz");
        }

        String cleanDate = tarih.trim();
        String cleanKahvalti = kahvalti.trim();
        String cleanAksam = aksamYemegi.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer existingId = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM yemekhane_takvimi WHERE tarih = ?")) {
                    ps.setString(1, cleanDate);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingId = rs.getInt("id");
                        }
                    }
                }

                int targetId;
                if (existingId != null) {
                    targetId = existingId;
                    try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE yemekhane_takvimi SET kahvalti = ?, aksam_yemegi = ? WHERE id = ?"
                    )) {
                        ps.setString(1, cleanKahvalti);
                        ps.setString(2, cleanAksam);
                        ps.setInt(3, targetId);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO yemekhane_takvimi (tarih, kahvalti, aksam_yemegi) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS
                    )) {
                        ps.setString(1, cleanDate);
                        ps.setString(2, cleanKahvalti);
                        ps.setString(3, cleanAksam);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            targetId = keys.getInt(1);
                        }
                    }
                }

                DbHelper.logEkle(conn, "YEMEKHANE_GUNCELLE", cleanDate + " tarihli yemekhane menüsü güncellendi.");
                conn.commit();
                return new YemekTakvimi(targetId, cleanDate, cleanKahvalti, cleanAksam);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Asansor> getAsansorler() throws SQLException {
        String sql = "SELECT id, asansor_adi, blok, durum, aciklama FROM asansorler ORDER BY id ASC";
        List<Asansor> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Asansor(
                    rs.getInt("id"),
                    rs.getString("asansor_adi"),
                    rs.getString("blok"),
                    rs.getString("durum"),
                    rs.getString("aciklama")
                ));
            }
        }
        return list;
    }

    public Asansor asansorDurumGuncelle(int id, String durum, String aciklama) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir asansör id zorunludur");
        }
        if (durum == null || durum.isBlank()) {
            throw new ApiException(400, "durum zorunludur");
        }
        String cleanDurum = durum.trim().toUpperCase(Locale.ROOT);
        if (!"CALISIYOR".equals(cleanDurum) && !"BOZUK".equals(cleanDurum)) {
            throw new ApiException(400, "durum sadece CALISIYOR veya BOZUK olabilir");
        }

        String cleanAciklama = (aciklama != null && !aciklama.isBlank())
            ? aciklama.trim()
            : ("CALISIYOR".equals(cleanDurum) ? "Sorunsuz çalışıyor" : "Teknik arıza / Bakım çalışması");

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String asansorAdi = null;
                String blok = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT asansor_adi, blok FROM asansorler WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            asansorAdi = rs.getString("asansor_adi");
                            blok = rs.getString("blok");
                        }
                    }
                }
                if (asansorAdi == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE asansorler SET durum = ?, aciklama = ? WHERE id = ?"
                )) {
                    ps.setString(1, cleanDurum);
                    ps.setString(2, cleanAciklama);
                    ps.setInt(3, id);
                    ps.executeUpdate();
                }

                String detay = asansorAdi + " (" + blok + ") durumu " + cleanDurum + " olarak güncellendi (" + cleanAciklama + ").";
                DbHelper.logEkle(conn, "ASANSOR_GUNCELLE", detay);
                conn.commit();
                return new Asansor(id, asansorAdi, blok, cleanDurum, cleanAciklama);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String getYoklamaOzetiJson() throws SQLException {
        try (Connection conn = DbHelper.getConnection()) {
            Set<Integer> izinliOgrenciler = new HashSet<>();
            String izinSql = "SELECT DISTINCT ogrenci_id FROM izin_talepleri " +
                             "WHERE durum = 'ONAYLANDI' AND bitis_tarihi >= CURDATE()";
            try (PreparedStatement ps = conn.prepareStatement(izinSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    izinliOgrenciler.add(rs.getInt("ogrenci_id"));
                }
            }

            int toplam = 0;
            int yurttaSayisi = 0;
            int disaridaSayisi = 0;
            int izinliSayisi = 0;
            StringBuilder ogrSb = new StringBuilder("[");

            String ogrSql = "SELECT id, ad_soyad, oda_no, yurtta_mi FROM kullanicilar WHERE rol = 'OGRENCI' AND durum = 'AKTIF' ORDER BY id ASC";
            try (PreparedStatement ps = conn.prepareStatement(ogrSql);
                 ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String adSoyad = rs.getString("ad_soyad");
                    String odaNo = rs.getString("oda_no");
                    boolean yurttaMi = rs.getBoolean("yurtta_mi");

                    toplam++;
                    String anlikDurum;
                    if (yurttaMi) {
                        anlikDurum = "ICERIDE";
                        yurttaSayisi++;
                    } else if (izinliOgrenciler.contains(id)) {
                        anlikDurum = "IZINLI";
                        izinliSayisi++;
                    } else {
                        anlikDurum = "DISARIDA";
                        disaridaSayisi++;
                    }

                    if (!first) ogrSb.append(",");
                    first = false;
                    ogrSb.append("{")
                        .append("\"id\":").append(id).append(",")
                        .append("\"ad_soyad\":").append(DbHelper.quoteJson(adSoyad)).append(",")
                        .append("\"oda_no\":").append(DbHelper.quoteJson(odaNo)).append(",")
                        .append("\"yurtta_mi\":").append(yurttaMi).append(",")
                        .append("\"anlik_durum\":").append(DbHelper.quoteJson(anlikDurum))
                        .append("}");
                }
            }
            ogrSb.append("]");

            StringBuilder logSb = new StringBuilder("[");
            String logSql = "SELECT id, ogrenci_id, ad_soyad, oda_no, islem_tipi, gec_giris, tarih " +
                            "FROM giris_cikis_log ORDER BY tarih DESC, id DESC LIMIT 20";
            try (PreparedStatement ps = conn.prepareStatement(logSql);
                 ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) logSb.append(",");
                    first = false;
                    GirisCikis gc = new GirisCikis(
                        rs.getInt("id"),
                        rs.getInt("ogrenci_id"),
                        rs.getString("ad_soyad"),
                        rs.getString("oda_no"),
                        rs.getString("islem_tipi"),
                        rs.getBoolean("gec_giris"),
                        rs.getTimestamp("tarih")
                    );
                    logSb.append(gc.toJson());
                }
            }
            logSb.append("]");

            return "{"
                + "\"toplam_ogrenci\":" + toplam + ","
                + "\"yurtta_sayisi\":" + yurttaSayisi + ","
                + "\"disarida_sayisi\":" + disaridaSayisi + ","
                + "\"izinli_sayisi\":" + izinliSayisi + ","
                + "\"ogrenciler\":" + ogrSb + ","
                + "\"son_hareketler\":" + logSb
                + "}";
        }
    }

    public String turnikeIslem(Integer ogrenciId, String islemTipi) throws SQLException {
        if (ogrenciId == null || ogrenciId <= 0) {
            throw new ApiException(400, "Geçerli bir ogrenciId zorunludur");
        }
        if (islemTipi == null || islemTipi.isBlank()) {
            throw new ApiException(400, "islemTipi (GIRIS veya CIKIS) zorunludur");
        }
        String tip = islemTipi.trim().toUpperCase(Locale.ROOT);
        if (!"GIRIS".equals(tip) && !"CIKIS".equals(tip)) {
            throw new ApiException(400, "islemTipi sadece GIRIS veya CIKIS olabilir");
        }

        boolean yeniYurttaMi = "GIRIS".equals(tip);
        LocalTime nowTr = LocalTime.now(ZoneId.of("Europe/Istanbul"));
        int hour = nowTr.getHour();
        boolean gecGiris = yeniYurttaMi && (hour >= 23 || hour < 6);

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String adSoyad;
                String odaNo;
                String selSql = "SELECT ad_soyad, oda_no FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI' FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Öğrenci bulunamadı");
                        }
                        adSoyad = rs.getString("ad_soyad");
                        odaNo = rs.getString("oda_no");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE kullanicilar SET yurtta_mi = ? WHERE id = ?")) {
                    ps.setBoolean(1, yeniYurttaMi);
                    ps.setInt(2, ogrenciId);
                    ps.executeUpdate();
                }

                int kayitId;
                String insSql = "INSERT INTO giris_cikis_log (ogrenci_id, ad_soyad, oda_no, islem_tipi, gec_giris) " +
                                "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, ogrenciId);
                    ps.setString(2, adSoyad);
                    ps.setString(3, odaNo);
                    ps.setString(4, tip);
                    ps.setBoolean(5, gecGiris);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        kayitId = keys.getInt(1);
                    }
                }

                Timestamp tarih = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT tarih FROM giris_cikis_log WHERE id = ?")) {
                    ps.setInt(1, kayitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tarih = rs.getTimestamp("tarih");
                        }
                    }
                }

                String detay = adSoyad + " (Oda " + (odaNo != null ? odaNo : "-") + ") turnikeden "
                    + (yeniYurttaMi ? "GİRİŞ" : "ÇIKIŞ") + " yaptı."
                    + (gecGiris ? " [GEÇ GİRİŞ]" : "");
                DbHelper.logEkle(conn, "TURNIKE_" + tip, detay);
                conn.commit();

                return "{"
                    + "\"id\":" + kayitId + ","
                    + "\"ogrenci_id\":" + ogrenciId + ","
                    + "\"ad_soyad\":" + DbHelper.quoteJson(adSoyad) + ","
                    + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
                    + "\"islem_tipi\":" + DbHelper.quoteJson(tip) + ","
                    + "\"gec_giris\":" + gecGiris + ","
                    + "\"yurtta_mi\":" + yeniYurttaMi + ","
                    + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
                    + "}";
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<IzinTalebi> getIzinTalepleri(Integer ogrenciId) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT id, ogrenci_id, ad_soyad, oda_no, " +
            "DATE_FORMAT(baslangic_tarihi, '%Y-%m-%d') AS baslangic_str, " +
            "DATE_FORMAT(bitis_tarihi, '%Y-%m-%d') AS bitis_str, " +
            "gidecegi_yer, durum, tarih FROM izin_talepleri "
        );
        if (ogrenciId != null && ogrenciId > 0) {
            sql.append("WHERE ogrenci_id = ? ");
        }
        sql.append("ORDER BY FIELD(durum, 'BEKLIYOR', 'ONAYLANDI', 'REDDEDILDI'), tarih DESC, id DESC");

        List<IzinTalebi> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (ogrenciId != null && ogrenciId > 0) {
                ps.setInt(1, ogrenciId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new IzinTalebi(
                        rs.getInt("id"),
                        rs.getInt("ogrenci_id"),
                        rs.getString("ad_soyad"),
                        rs.getString("oda_no"),
                        rs.getString("baslangic_str"),
                        rs.getString("bitis_str"),
                        rs.getString("gidecegi_yer"),
                        rs.getString("durum"),
                        rs.getTimestamp("tarih")
                    ));
                }
            }
        }
        return list;
    }

    public IzinTalebi izinTalebiOlustur(Integer ogrenciId, String baslangicTarihi, String bitisTarihi, String gidecegiYer)
            throws SQLException {
        if (ogrenciId == null || ogrenciId <= 0) {
            throw new ApiException(400, "Geçerli bir ogrenciId zorunludur");
        }
        if (baslangicTarihi == null || !baslangicTarihi.trim().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new ApiException(400, "Geçerli başlangıç tarihi (YYYY-MM-DD) zorunludur");
        }
        if (bitisTarihi == null || !bitisTarihi.trim().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new ApiException(400, "Geçerli bitiş tarihi (YYYY-MM-DD) zorunludur");
        }
        if (gidecegiYer == null || gidecegiYer.isBlank()) {
            throw new ApiException(400, "Gideceği yer bilgisi zorunludur");
        }

        String cleanBas = baslangicTarihi.trim();
        String cleanBit = bitisTarihi.trim();
        if (LocalDate.parse(cleanBit).isBefore(LocalDate.parse(cleanBas))) {
            throw new ApiException(400, "Bitiş tarihi başlangıç tarihinden önce olamaz");
        }
        String cleanYer = gidecegiYer.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String adSoyad;
                String odaNo;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ad_soyad, oda_no FROM kullanicilar WHERE id = ?")) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Öğrenci bulunamadı");
                        }
                        adSoyad = rs.getString("ad_soyad");
                        odaNo = rs.getString("oda_no");
                    }
                }

                int izinId;
                String insSql = "INSERT INTO izin_talepleri (ogrenci_id, ad_soyad, oda_no, baslangic_tarihi, bitis_tarihi, gidecegi_yer, durum) " +
                                "VALUES (?, ?, ?, ?, ?, ?, 'BEKLIYOR')";
                try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, ogrenciId);
                    ps.setString(2, adSoyad);
                    ps.setString(3, odaNo);
                    ps.setString(4, cleanBas);
                    ps.setString(5, cleanBit);
                    ps.setString(6, cleanYer);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        izinId = keys.getInt(1);
                    }
                }

                Timestamp tarih = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT tarih FROM izin_talepleri WHERE id = ?")) {
                    ps.setInt(1, izinId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tarih = rs.getTimestamp("tarih");
                        }
                    }
                }

                String detay = adSoyad + " (Oda " + (odaNo != null ? odaNo : "-") + ") "
                    + cleanBas + " - " + cleanBit + " tarihleri için evci izni istedi (" + cleanYer + ").";
                DbHelper.logEkle(conn, "IZIN_TALEBI_OLUSTUR", detay);
                conn.commit();

                return new IzinTalebi(izinId, ogrenciId, adSoyad, odaNo, cleanBas, cleanBit, cleanYer, "BEKLIYOR", tarih);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public IzinTalebi izinDurumGuncelle(int id, String durum) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir izin id zorunludur");
        }
        if (durum == null || durum.isBlank()) {
            throw new ApiException(400, "durum zorunludur");
        }
        String cleanDurum = durum.trim().toUpperCase(Locale.ROOT);
        if (!"ONAYLANDI".equals(cleanDurum) && !"REDDEDILDI".equals(cleanDurum)) {
            throw new ApiException(400, "durum sadece ONAYLANDI veya REDDEDILDI olabilir");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                IzinTalebi existing = null;
                String selSql = "SELECT id, ogrenci_id, ad_soyad, oda_no, " +
                                "DATE_FORMAT(baslangic_tarihi, '%Y-%m-%d') AS baslangic_str, " +
                                "DATE_FORMAT(bitis_tarihi, '%Y-%m-%d') AS bitis_str, " +
                                "gidecegi_yer, tarih FROM izin_talepleri WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existing = new IzinTalebi(
                                rs.getInt("id"),
                                rs.getInt("ogrenci_id"),
                                rs.getString("ad_soyad"),
                                rs.getString("oda_no"),
                                rs.getString("baslangic_str"),
                                rs.getString("bitis_str"),
                                rs.getString("gidecegi_yer"),
                                cleanDurum,
                                rs.getTimestamp("tarih")
                            );
                        }
                    }
                }
                if (existing == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE izin_talepleri SET durum = ? WHERE id = ?")) {
                    ps.setString(1, cleanDurum);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                String detay = "#" + id + " nolu izin talebi (" + existing.getAdSoyad() + ") idare tarafından " + cleanDurum + " olarak güncellendi.";
                DbHelper.logEkle(conn, "IZIN_DURUM_GUNCELLE", detay);
                conn.commit();
                return existing;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Duyuru> getDuyurular() throws SQLException {
        String sql = "SELECT id, baslik, icerik, tarih FROM duyurular ORDER BY tarih DESC, id DESC";
        List<Duyuru> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Duyuru(
                    rs.getInt("id"),
                    rs.getString("baslik"),
                    rs.getString("icerik"),
                    rs.getTimestamp("tarih")
                ));
            }
        }
        return list;
    }

    public Duyuru duyuruEkle(String baslik, String icerik) throws SQLException {
        if (baslik == null || baslik.isBlank()) {
            throw new ApiException(400, "Duyuru başlığı zorunludur");
        }
        if (icerik == null || icerik.isBlank()) {
            throw new ApiException(400, "Duyuru içeriği zorunludur");
        }
        String cleanBaslik = baslik.trim();
        String cleanIcerik = icerik.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId;
                String insSql = "INSERT INTO duyurular (baslik, icerik) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, cleanBaslik);
                    ps.setString(2, cleanIcerik);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        newId = keys.getInt(1);
                    }
                }

                Timestamp tarih = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT tarih FROM duyurular WHERE id = ?")) {
                    ps.setInt(1, newId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tarih = rs.getTimestamp("tarih");
                        }
                    }
                }

                DbHelper.logEkle(conn, "DUYURU_YAYINLA", "Yeni yurt duyurusu yayınlandı: " + cleanBaslik);
                conn.commit();
                return new Duyuru(newId, cleanBaslik, cleanIcerik, tarih);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean duyuruSil(int id) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir duyuru id zorunludur");
        }
        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String baslik = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT baslik FROM duyurular WHERE id = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            baslik = rs.getString("baslik");
                        }
                    }
                }
                if (baslik == null) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM duyurular WHERE id = ?")) {
                    ps.setInt(1, id);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                DbHelper.logEkle(conn, "DUYURU_SIL", "#" + id + " (" + baslik + ") duyurusu silindi.");
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Ogrenci ogrenciKaydet(String adSoyad, String tcNo, String sifre, String odaNo, BigDecimal bakiye)
            throws SQLException {
        if (adSoyad == null || adSoyad.isBlank()) {
            throw new ApiException(400, "Ad Soyad zorunludur");
        }
        if (tcNo == null || !tcNo.trim().matches("^\\d{11}$")) {
            throw new ApiException(400, "TC Kimlik No 11 haneli rakamlardan oluşmalıdır");
        }
        if (sifre == null || sifre.isBlank()) {
            throw new ApiException(400, "Şifre zorunludur");
        }
        if (odaNo == null || odaNo.isBlank()) {
            throw new ApiException(400, "Oda No zorunludur");
        }
        BigDecimal cleanBakiye = bakiye != null ? bakiye : BigDecimal.valueOf(500.00);
        if (cleanBakiye.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(400, "Başlangıç bakiyesi negatif olamaz");
        }

        String cleanAd = adSoyad.trim();
        String cleanTc = tcNo.trim();
        String cleanSifre = sifre.trim();
        String cleanOda = odaNo.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM kullanicilar WHERE tc_no = ?")) {
                    ps.setString(1, cleanTc);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            throw new ApiException(409, "Bu TC Kimlik No ile kayıtlı bir kullanıcı zaten var");
                        }
                    }
                }

                int newId;
                String insSql = "INSERT INTO kullanicilar (tc_no, sifre, ad_soyad, oda_no, rol, bakiye, yurtta_mi, durum) " +
                                "VALUES (?, ?, ?, ?, 'OGRENCI', ?, TRUE, 'AKTIF')";
                try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, cleanTc);
                    ps.setString(2, cleanSifre);
                    ps.setString(3, cleanAd);
                    ps.setString(4, cleanOda);
                    ps.setBigDecimal(5, cleanBakiye);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        newId = keys.getInt(1);
                    }
                }

                String detay = String.format(
                    Locale.US,
                    "Yeni öğrenci kaydedildi: %s (TC: %s, Oda: %s, Bakiye: %.2f TL)",
                    cleanAd, cleanTc, cleanOda, cleanBakiye
                );
                DbHelper.logEkle(conn, "OGRENCI_KAYIT", detay);
                conn.commit();

                return new Ogrenci(newId, cleanTc, cleanSifre, cleanAd, cleanOda, cleanBakiye, true, "AKTIF", null);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean ogrenciSil(int id) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir öğrenci id zorunludur");
        }
        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String adSoyad = null;
                String tcNo = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ad_soyad, tc_no FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI'")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            adSoyad = rs.getString("ad_soyad");
                            tcNo = rs.getString("tc_no");
                        }
                    }
                }
                if (adSoyad == null) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI'")) {
                    ps.setInt(1, id);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                DbHelper.logEkle(conn, "OGRENCI_SIL", "Öğrenci kaydı tamamen silindi: " + adSoyad + " (TC: " + tcNo + ")");
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Ogrenci ogrenciYurttanAt(int id, String neden) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir öğrenci id zorunludur");
        }
        if (neden == null || neden.isBlank()) {
            throw new ApiException(400, "Yurttan atılma nedeni zorunludur");
        }
        String cleanNeden = neden.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Ogrenci ogrenci = null;
                String selSql = "SELECT id, tc_no, sifre, ad_soyad, oda_no, bakiye FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI' FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ogrenci = new Ogrenci(
                                rs.getInt("id"),
                                rs.getString("tc_no"),
                                rs.getString("sifre"),
                                rs.getString("ad_soyad"),
                                rs.getString("oda_no"),
                                rs.getBigDecimal("bakiye"),
                                false,
                                "ATILDI",
                                cleanNeden
                            );
                        }
                    }
                }
                if (ogrenci == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE kullanicilar SET durum = 'ATILDI', atilma_nedeni = ?, yurtta_mi = FALSE, ayrilis_tarihi = NOW() WHERE id = ?"
                )) {
                    ps.setString(1, cleanNeden);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                DbHelper.logEkle(
                    conn,
                    "OGRENCI_YURTTAN_AT",
                    ogrenci.getAdSoyad() + " (Oda " + ogrenci.getOdaNo() + ") yurttan atıldı. Neden: " + cleanNeden
                );
                conn.commit();
                return ogrenci;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Sikayet> getSikayetler(Integer ogrenciId) throws SQLException {
        try (Connection conn = DbHelper.getConnection()) {
            Set<Integer> imzalananlar = new HashSet<>();
            if (ogrenciId != null && ogrenciId > 0) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT sikayet_id FROM sikayet_imzalari WHERE ogrenci_id = ?")) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            imzalananlar.add(rs.getInt("sikayet_id"));
                        }
                    }
                }
            }

            String sql = "SELECT id, sikayet_edilen_id, sikayet_edilen_ad, oda_no, neden, baslatan_id, baslatan_ad, " +
                         "imza_sayisi, durum, tarih FROM sikayetler " +
                         "ORDER BY FIELD(durum, 'IDAREYE_ILETILDI', 'IMZA_TOPLANIYOR', 'ISLEM_YAPILDI', 'REDDEDILDI'), tarih DESC, id DESC";
            List<Sikayet> list = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    list.add(new Sikayet(
                        id,
                        rs.getInt("sikayet_edilen_id"),
                        rs.getString("sikayet_edilen_ad"),
                        rs.getString("oda_no"),
                        rs.getString("neden"),
                        rs.getInt("baslatan_id"),
                        rs.getString("baslatan_ad"),
                        rs.getInt("imza_sayisi"),
                        rs.getString("durum"),
                        rs.getTimestamp("tarih"),
                        imzalananlar.contains(id)
                    ));
                }
            }
            return list;
        }
    }

    public Sikayet sikayetBaslat(Integer baslatanId, Integer sikayetEdilenId, String neden) throws SQLException {
        if (baslatanId == null || baslatanId <= 0 || sikayetEdilenId == null || sikayetEdilenId <= 0) {
            throw new ApiException(400, "Geçerli baslatanId ve sikayetEdilenId zorunludur");
        }
        if (baslatanId.equals(sikayetEdilenId)) {
            throw new ApiException(400, "Kendinizi şikayet edemezsiniz");
        }
        if (neden == null || neden.isBlank()) {
            throw new ApiException(400, "Şikayet nedeni zorunludur");
        }
        String cleanNeden = neden.trim();

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String baslatanAd = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ad_soyad FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI' AND durum = 'AKTIF'")) {
                    ps.setInt(1, baslatanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            baslatanAd = rs.getString("ad_soyad");
                        }
                    }
                }
                if (baslatanAd == null) {
                    conn.rollback();
                    throw new ApiException(404, "Başlatan aktif öğrenci bulunamadı");
                }

                String hedefAd = null;
                String hedefOda = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ad_soyad, oda_no FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI' AND durum = 'AKTIF'")) {
                    ps.setInt(1, sikayetEdilenId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            hedefAd = rs.getString("ad_soyad");
                            hedefOda = rs.getString("oda_no");
                        }
                    }
                }
                if (hedefAd == null) {
                    conn.rollback();
                    throw new ApiException(404, "Şikayet edilen aktif öğrenci bulunamadı");
                }

                int sikayetId;
                String insSql = "INSERT INTO sikayetler (sikayet_edilen_id, sikayet_edilen_ad, oda_no, neden, baslatan_id, baslatan_ad, imza_sayisi, durum) " +
                                "VALUES (?, ?, ?, ?, ?, ?, 1, 'IMZA_TOPLANIYOR')";
                try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, sikayetEdilenId);
                    ps.setString(2, hedefAd);
                    ps.setString(3, hedefOda);
                    ps.setString(4, cleanNeden);
                    ps.setInt(5, baslatanId);
                    ps.setString(6, baslatanAd);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        sikayetId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO sikayet_imzalari (sikayet_id, ogrenci_id) VALUES (?, ?)")) {
                    ps.setInt(1, sikayetId);
                    ps.setInt(2, baslatanId);
                    ps.executeUpdate();
                }

                Timestamp tarih = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT tarih FROM sikayetler WHERE id = ?")) {
                    ps.setInt(1, sikayetId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tarih = rs.getTimestamp("tarih");
                        }
                    }
                }

                DbHelper.logEkle(
                    conn,
                    "SIKAYET_BASLAT",
                    baslatanAd + ", " + hedefAd + " (Oda " + hedefOda + ") hakkında imza kampanyası başlattı."
                );
                conn.commit();

                return new Sikayet(sikayetId, sikayetEdilenId, hedefAd, hedefOda, cleanNeden,
                    baslatanId, baslatanAd, 1, "IMZA_TOPLANIYOR", tarih, true);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Sikayet sikayetImzala(int sikayetId, Integer ogrenciId) throws SQLException {
        if (sikayetId <= 0 || ogrenciId == null || ogrenciId <= 0) {
            throw new ApiException(400, "Geçerli sikayetId ve ogrenciId zorunludur");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int sikayetEdilenId;
                String sikayetEdilenAd;
                String odaNo;
                String neden;
                int baslatanId;
                String baslatanAd;
                int imzaSayisi;
                String durum;
                Timestamp tarih;

                String selSql = "SELECT sikayet_edilen_id, sikayet_edilen_ad, oda_no, neden, baslatan_id, baslatan_ad, " +
                                "imza_sayisi, durum, tarih FROM sikayetler WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, sikayetId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return null;
                        }
                        sikayetEdilenId = rs.getInt("sikayet_edilen_id");
                        sikayetEdilenAd = rs.getString("sikayet_edilen_ad");
                        odaNo = rs.getString("oda_no");
                        neden = rs.getString("neden");
                        baslatanId = rs.getInt("baslatan_id");
                        baslatanAd = rs.getString("baslatan_ad");
                        imzaSayisi = rs.getInt("imza_sayisi");
                        durum = rs.getString("durum");
                        tarih = rs.getTimestamp("tarih");
                    }
                }

                if (ogrenciId == sikayetEdilenId) {
                    conn.rollback();
                    throw new ApiException(400, "Hakkınızdaki şikayeti imzalayamazsınız");
                }
                if ("ISLEM_YAPILDI".equalsIgnoreCase(durum) || "REDDEDILDI".equalsIgnoreCase(durum)) {
                    conn.rollback();
                    throw new ApiException(400, "Kapanmış bir şikayete imza verilemez");
                }

                String imzalayanAd = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT ad_soyad FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI' AND durum = 'AKTIF'")) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            imzalayanAd = rs.getString("ad_soyad");
                        }
                    }
                }
                if (imzalayanAd == null) {
                    conn.rollback();
                    throw new ApiException(404, "İmza verecek aktif öğrenci bulunamadı");
                }

                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM sikayet_imzalari WHERE sikayet_id = ? AND ogrenci_id = ?")) {
                    ps.setInt(1, sikayetId);
                    ps.setInt(2, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            throw new ApiException(409, "Bu şikayete zaten imza verdiniz");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO sikayet_imzalari (sikayet_id, ogrenci_id) VALUES (?, ?)")) {
                    ps.setInt(1, sikayetId);
                    ps.setInt(2, ogrenciId);
                    ps.executeUpdate();
                }

                int yeniImza = imzaSayisi + 1;
                String yeniDurum = yeniImza >= 3 ? "IDAREYE_ILETILDI" : durum;

                try (PreparedStatement ps = conn.prepareStatement("UPDATE sikayetler SET imza_sayisi = ?, durum = ? WHERE id = ?")) {
                    ps.setInt(1, yeniImza);
                    ps.setString(2, yeniDurum);
                    ps.setInt(3, sikayetId);
                    ps.executeUpdate();
                }

                String detay = imzalayanAd + ", #" + sikayetId + " nolu şikayete imza verdi (" + yeniImza + "/3)."
                    + ("IDAREYE_ILETILDI".equals(yeniDurum) ? " Şikayet idareye iletildi!" : "");
                DbHelper.logEkle(conn, "SIKAYET_IMZALA", detay);
                conn.commit();

                return new Sikayet(sikayetId, sikayetEdilenId, sikayetEdilenAd, odaNo, neden,
                    baslatanId, baslatanAd, yeniImza, yeniDurum, tarih, true);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Sikayet sikayetDurumGuncelle(int sikayetId, String durum) throws SQLException {
        if (sikayetId <= 0) {
            throw new ApiException(400, "Geçerli bir şikayet id zorunludur");
        }
        if (durum == null || durum.isBlank()) {
            throw new ApiException(400, "durum zorunludur");
        }
        String cleanDurum = durum.trim().toUpperCase(Locale.ROOT);
        if (!"ISLEM_YAPILDI".equals(cleanDurum) && !"REDDEDILDI".equals(cleanDurum)) {
            throw new ApiException(400, "durum sadece ISLEM_YAPILDI veya REDDEDILDI olabilir");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Sikayet existing = null;
                String selSql = "SELECT id, sikayet_edilen_id, sikayet_edilen_ad, oda_no, neden, baslatan_id, baslatan_ad, imza_sayisi, tarih " +
                                "FROM sikayetler WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, sikayetId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existing = new Sikayet(
                                rs.getInt("id"),
                                rs.getInt("sikayet_edilen_id"),
                                rs.getString("sikayet_edilen_ad"),
                                rs.getString("oda_no"),
                                rs.getString("neden"),
                                rs.getInt("baslatan_id"),
                                rs.getString("baslatan_ad"),
                                rs.getInt("imza_sayisi"),
                                cleanDurum,
                                rs.getTimestamp("tarih"),
                                false
                            );
                        }
                    }
                }
                if (existing == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE sikayetler SET durum = ? WHERE id = ?")) {
                    ps.setString(1, cleanDurum);
                    ps.setInt(2, sikayetId);
                    ps.executeUpdate();
                }

                DbHelper.logEkle(
                    conn,
                    "SIKAYET_DURUM_GUNCELLE",
                    "#" + sikayetId + " nolu şikayet (" + existing.getSikayetEdilenAd() + ") durumu: " + cleanDurum
                );
                conn.commit();
                return existing;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<SosyalAlan> getSosyalAlanlar() throws SQLException {
        String sql = "SELECT id, alan_adi, kapasite, aciklama, durum FROM sosyal_alanlar ORDER BY id ASC";
        List<SosyalAlan> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SosyalAlan(
                    rs.getInt("id"),
                    rs.getString("alan_adi"),
                    rs.getInt("kapasite"),
                    rs.getString("aciklama"),
                    rs.getString("durum")
                ));
            }
        }
        return list;
    }

    public SosyalAlan sosyalAlanDurumGuncelle(int id, String durum) throws SQLException {
        if (id <= 0) {
            throw new ApiException(400, "Geçerli bir sosyal alan id zorunludur");
        }
        if (durum == null || durum.isBlank()) {
            throw new ApiException(400, "durum zorunludur");
        }
        String cleanDurum = durum.trim().toUpperCase(Locale.ROOT);
        if (!"ACIK".equals(cleanDurum) && !"BAKIMDA".equals(cleanDurum)) {
            throw new ApiException(400, "durum sadece ACIK veya BAKIMDA olabilir");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                SosyalAlan existing = null;
                String selSql = "SELECT id, alan_adi, kapasite, aciklama FROM sosyal_alanlar WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existing = new SosyalAlan(
                                rs.getInt("id"),
                                rs.getString("alan_adi"),
                                rs.getInt("kapasite"),
                                rs.getString("aciklama"),
                                cleanDurum
                            );
                        }
                    }
                }
                if (existing == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE sosyal_alanlar SET durum = ? WHERE id = ?")) {
                    ps.setString(1, cleanDurum);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                DbHelper.logEkle(
                    conn,
                    "SOSYAL_ALAN_GUNCELLE",
                    existing.getAlanAdi() + " durumu '" + cleanDurum + "' olarak güncellendi."
                );
                conn.commit();
                return existing;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Randevu> getRandevular(Integer ogrenciId) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT id, ogrenci_id, ad_soyad, oda_no, alan_id, alan_adi, " +
            "DATE_FORMAT(tarih, '%Y-%m-%d') AS tarih_str, saat_dilimi, hizmet_detayi, durum, olusturma_tarihi " +
            "FROM randevular WHERE durum = 'AKTIF' "
        );
        if (ogrenciId != null && ogrenciId > 0) {
            sql.append("AND ogrenci_id = ? ");
        }
        sql.append("ORDER BY tarih ASC, saat_dilimi ASC, id DESC");

        List<Randevu> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (ogrenciId != null && ogrenciId > 0) {
                ps.setInt(1, ogrenciId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Randevu(
                        rs.getInt("id"),
                        rs.getInt("ogrenci_id"),
                        rs.getString("ad_soyad"),
                        rs.getString("oda_no"),
                        rs.getInt("alan_id"),
                        rs.getString("alan_adi"),
                        rs.getString("tarih_str"),
                        rs.getString("saat_dilimi"),
                        rs.getString("hizmet_detayi"),
                        rs.getString("durum"),
                        rs.getTimestamp("olusturma_tarihi")
                    ));
                }
            }
        }
        return list;
    }

    public Randevu randevuOlustur(Integer ogrenciId, Integer alanId, String tarih, String saatDilimi, String hizmetDetayi)
            throws SQLException {
        if (ogrenciId == null || ogrenciId <= 0) {
            throw new ApiException(400, "Geçerli bir ogrenciId zorunludur");
        }
        if (alanId == null || alanId <= 0) {
            throw new ApiException(400, "Geçerli bir alanId zorunludur");
        }
        if (tarih == null || tarih.isBlank()) {
            throw new ApiException(400, "tarih zorunludur");
        }
        if (saatDilimi == null || saatDilimi.isBlank()) {
            throw new ApiException(400, "saatDilimi zorunludur");
        }

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(tarih.trim());
        } catch (Exception e) {
            throw new ApiException(400, "Geçerli bir tarih formatı (YYYY-MM-DD) giriniz");
        }
        String cleanTarih = parsedDate.toString();
        String cleanSaat = saatDilimi.trim();
        String cleanHizmet = (hizmetDetayi != null && !hizmetDetayi.isBlank()) ? hizmetDetayi.trim() : null;

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String adSoyad = null;
                String odaNo = null;
                String ogrDurum = null;
                String userSql = "SELECT ad_soyad, oda_no, durum FROM kullanicilar WHERE id = ? AND rol = 'OGRENCI'";
                try (PreparedStatement ps = conn.prepareStatement(userSql)) {
                    ps.setInt(1, ogrenciId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            adSoyad = rs.getString("ad_soyad");
                            odaNo = rs.getString("oda_no");
                            ogrDurum = rs.getString("durum");
                        }
                    }
                }
                if (adSoyad == null) {
                    conn.rollback();
                    throw new ApiException(404, "Öğrenci bulunamadı");
                }
                if ("ATILDI".equalsIgnoreCase(ogrDurum)) {
                    conn.rollback();
                    throw new ApiException(403, "Yurttan ilişiği kesilmiş öğrenci randevu alamaz");
                }

                String alanAdi;
                int kapasite;
                String alanDurum;
                String areaSql = "SELECT alan_adi, kapasite, durum FROM sosyal_alanlar WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(areaSql)) {
                    ps.setInt(1, alanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new ApiException(404, "Sosyal alan bulunamadı");
                        }
                        alanAdi = rs.getString("alan_adi");
                        kapasite = rs.getInt("kapasite");
                        alanDurum = rs.getString("durum");
                    }
                }

                if (!"ACIK".equalsIgnoreCase(alanDurum)) {
                    conn.rollback();
                    throw new ApiException(409, alanAdi + " şu anda bakımda olduğu için randevu alınamaz.");
                }

                if (alanAdi.toLowerCase(Locale.ROOT).contains("spa")) {
                    if (cleanHizmet == null) {
                        conn.rollback();
                        throw new ApiException(400, "Spa & Masaj Salonu için masaj çeşidi seçimi zorunludur.");
                    }
                } else {
                    cleanHizmet = null;
                }

                String dupSql = "SELECT id FROM randevular WHERE ogrenci_id = ? AND tarih = ? AND saat_dilimi = ? AND durum = 'AKTIF'";
                try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                    ps.setInt(1, ogrenciId);
                    ps.setString(2, cleanTarih);
                    ps.setString(3, cleanSaat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            throw new ApiException(409, cleanTarih + " " + cleanSaat + " saat diliminde zaten aktif bir randevunuz bulunuyor.");
                        }
                    }
                }

                int mevcutSayi = 0;
                String capSql = "SELECT COUNT(*) AS cnt FROM randevular WHERE alan_id = ? AND tarih = ? AND saat_dilimi = ? AND durum = 'AKTIF'";
                try (PreparedStatement ps = conn.prepareStatement(capSql)) {
                    ps.setInt(1, alanId);
                    ps.setString(2, cleanTarih);
                    ps.setString(3, cleanSaat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            mevcutSayi = rs.getInt("cnt");
                        }
                    }
                }

                if (mevcutSayi >= kapasite) {
                    conn.rollback();
                    throw new ApiException(409, alanAdi + " için " + cleanTarih + " " + cleanSaat + " saat dilimi kapasitesi (" + kapasite + "/" + kapasite + ") doludur.");
                }

                int randevuId;
                String insSql = "INSERT INTO randevular (ogrenci_id, ad_soyad, oda_no, alan_id, alan_adi, tarih, saat_dilimi, hizmet_detayi, durum) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'AKTIF')";
                try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, ogrenciId);
                    ps.setString(2, adSoyad);
                    ps.setString(3, odaNo);
                    ps.setInt(4, alanId);
                    ps.setString(5, alanAdi);
                    ps.setString(6, cleanTarih);
                    ps.setString(7, cleanSaat);
                    ps.setString(8, cleanHizmet);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        randevuId = keys.getInt(1);
                    }
                }

                Timestamp olusturmaTarihi = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT olusturma_tarihi FROM randevular WHERE id = ?")) {
                    ps.setInt(1, randevuId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            olusturmaTarihi = rs.getTimestamp("olusturma_tarihi");
                        }
                    }
                }

                String detay = adSoyad + " (Oda " + (odaNo != null ? odaNo : "-") + ") -> " + alanAdi
                    + " [" + cleanTarih + " " + cleanSaat + "]"
                    + (cleanHizmet != null ? " (" + cleanHizmet + ")" : "");
                DbHelper.logEkle(conn, "RANDEVU_OLUSTUR", detay);
                conn.commit();

                return new Randevu(
                    randevuId, ogrenciId, adSoyad, odaNo, alanId, alanAdi,
                    cleanTarih, cleanSaat, cleanHizmet, "AKTIF", olusturmaTarihi
                );
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Randevu randevuIptalEt(int randevuId) throws SQLException {
        if (randevuId <= 0) {
            throw new ApiException(400, "Geçerli bir randevu id zorunludur");
        }

        try (Connection conn = DbHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Randevu existing = null;
                String selSql = "SELECT id, ogrenci_id, ad_soyad, oda_no, alan_id, alan_adi, " +
                                "DATE_FORMAT(tarih, '%Y-%m-%d') AS tarih_str, saat_dilimi, hizmet_detayi, durum, olusturma_tarihi " +
                                "FROM randevular WHERE id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selSql)) {
                    ps.setInt(1, randevuId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existing = new Randevu(
                                rs.getInt("id"),
                                rs.getInt("ogrenci_id"),
                                rs.getString("ad_soyad"),
                                rs.getString("oda_no"),
                                rs.getInt("alan_id"),
                                rs.getString("alan_adi"),
                                rs.getString("tarih_str"),
                                rs.getString("saat_dilimi"),
                                rs.getString("hizmet_detayi"),
                                rs.getString("durum"),
                                rs.getTimestamp("olusturma_tarihi")
                            );
                        }
                    }
                }
                if (existing == null) {
                    conn.rollback();
                    return null;
                }
                if ("IPTAL".equalsIgnoreCase(existing.getDurum())) {
                    conn.rollback();
                    throw new ApiException(409, "Bu randevu zaten iptal edilmiş.");
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE randevular SET durum = 'IPTAL' WHERE id = ?")) {
                    ps.setInt(1, randevuId);
                    ps.executeUpdate();
                }
                existing.setDurum("IPTAL");

                String detay = "#" + randevuId + " nolu randevu (" + existing.getAdSoyad() + " - " + existing.getAlanAdi()
                    + " " + existing.getTarih() + " " + existing.getSaatDilimi() + ") iptal edildi.";
                DbHelper.logEkle(conn, "RANDEVU_IPTAL", detay);
                conn.commit();
                return existing;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String getAylikRaporJson() throws SQLException {
        try (Connection conn = DbHelper.getConnection()) {
            BigDecimal toplamCiro = BigDecimal.ZERO;
            StringBuilder kantinJson = new StringBuilder("[");
            String kantinSql =
                "SELECT u.id, u.isim AS urun_adi, u.stok AS mevcut_stok, " +
                "COUNT(s.id) AS satilan_adet, COALESCE(SUM(s.fiyat), 0) AS toplam_ciro " +
                "FROM kantin_urunleri u " +
                "LEFT JOIN kantin_siparisleri s ON s.urun_id = u.id AND s.tarih >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                "GROUP BY u.id, u.isim, u.stok " +
                "ORDER BY satilan_adet DESC, toplam_ciro DESC, u.id ASC";
            try (PreparedStatement ps = conn.prepareStatement(kantinSql);
                 ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    String urunAdi = rs.getString("urun_adi");
                    int mevcutStok = rs.getInt("mevcut_stok");
                    int satilanAdet = rs.getInt("satilan_adet");
                    BigDecimal urunCiro = rs.getBigDecimal("toplam_ciro");
                    if (urunCiro == null) urunCiro = BigDecimal.ZERO;
                    toplamCiro = toplamCiro.add(urunCiro);
                    int onerilenAlim = (satilanAdet + 10) > mevcutStok ? ((satilanAdet + 10) - mevcutStok) : 0;

                    if (!first) kantinJson.append(",");
                    first = false;
                    kantinJson.append("{")
                        .append("\"urun_id\":").append(rs.getInt("id")).append(",")
                        .append("\"urun_adi\":").append(DbHelper.quoteJson(urunAdi)).append(",")
                        .append("\"satilan_adet\":").append(satilanAdet).append(",")
                        .append("\"toplam_ciro\":").append(DbHelper.formatDecimal(urunCiro)).append(",")
                        .append("\"mevcut_stok\":").append(mevcutStok).append(",")
                        .append("\"onerilen_alim_adedi\":").append(onerilenAlim)
                        .append("}");
                }
            }
            kantinJson.append("]");

            StringBuilder alanlarJson = new StringBuilder("[");
            int toplamRandevu = 0;
            String aktSql =
                "SELECT sa.id, sa.alan_adi, sa.kapasite, COUNT(r.id) AS randevu_sayisi " +
                "FROM sosyal_alanlar sa " +
                "LEFT JOIN randevular r ON r.alan_id = sa.id AND r.durum = 'AKTIF' " +
                "AND r.olusturma_tarihi >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                "GROUP BY sa.id, sa.alan_adi, sa.kapasite " +
                "ORDER BY randevu_sayisi DESC, sa.id ASC";
            try (PreparedStatement ps = conn.prepareStatement(aktSql);
                 ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    int cnt = rs.getInt("randevu_sayisi");
                    toplamRandevu += cnt;
                    if (!first) alanlarJson.append(",");
                    first = false;
                    alanlarJson.append("{")
                        .append("\"alan_id\":").append(rs.getInt("id")).append(",")
                        .append("\"alan_adi\":").append(DbHelper.quoteJson(rs.getString("alan_adi"))).append(",")
                        .append("\"kapasite\":").append(rs.getInt("kapasite")).append(",")
                        .append("\"randevu_sayisi\":").append(cnt)
                        .append("}");
                }
            }
            alanlarJson.append("]");

            String topMasaj = null;
            int topMasajSayisi = 0;
            String masajSql =
                "SELECT hizmet_detayi, COUNT(*) AS cnt " +
                "FROM randevular " +
                "WHERE durum = 'AKTIF' AND hizmet_detayi IS NOT NULL AND hizmet_detayi <> '' " +
                "AND olusturma_tarihi >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                "GROUP BY hizmet_detayi ORDER BY cnt DESC, hizmet_detayi ASC LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(masajSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    topMasaj = rs.getString("hizmet_detayi");
                    topMasajSayisi = rs.getInt("cnt");
                }
            }

            int izinAlanOgrenci = 0;
            int toplamIzin = 0;
            int onaylananIzin = 0;
            int bekleyenIzin = 0;
            int reddedilenIzin = 0;
            String izinSql =
                "SELECT COUNT(DISTINCT ogrenci_id) AS ogr_cnt, COUNT(*) AS tot_cnt, " +
                "COALESCE(SUM(CASE WHEN durum = 'ONAYLANDI' THEN 1 ELSE 0 END), 0) AS onay_cnt, " +
                "COALESCE(SUM(CASE WHEN durum = 'BEKLIYOR' THEN 1 ELSE 0 END), 0) AS bekl_cnt, " +
                "COALESCE(SUM(CASE WHEN durum = 'REDDEDILDI' THEN 1 ELSE 0 END), 0) AS red_cnt " +
                "FROM izin_talepleri WHERE tarih >= DATE_SUB(NOW(), INTERVAL 30 DAY)";
            try (PreparedStatement ps = conn.prepareStatement(izinSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    izinAlanOgrenci = rs.getInt("ogr_cnt");
                    toplamIzin = rs.getInt("tot_cnt");
                    onaylananIzin = rs.getInt("onay_cnt");
                    bekleyenIzin = rs.getInt("bekl_cnt");
                    reddedilenIzin = rs.getInt("red_cnt");
                }
            }

            StringBuilder yeniJson = new StringBuilder("[");
            int yeniSayisi = 0;
            String yeniSql =
                "SELECT id, ad_soyad, oda_no, kayit_tarihi FROM kullanicilar " +
                "WHERE rol = 'OGRENCI' AND kayit_tarihi >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                "ORDER BY kayit_tarihi DESC, id DESC";
            try (PreparedStatement ps = conn.prepareStatement(yeniSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (yeniSayisi > 0) yeniJson.append(",");
                    yeniSayisi++;
                    yeniJson.append("{")
                        .append("\"id\":").append(rs.getInt("id")).append(",")
                        .append("\"ad_soyad\":").append(DbHelper.quoteJson(rs.getString("ad_soyad"))).append(",")
                        .append("\"oda_no\":").append(DbHelper.quoteJson(rs.getString("oda_no"))).append(",")
                        .append("\"kayit_tarihi\":").append(DbHelper.formatTimestamp(rs.getTimestamp("kayit_tarihi")))
                        .append("}");
                }
            }
            yeniJson.append("]");

            StringBuilder ayrilanJson = new StringBuilder("[");
            int ayrilanSayisi = 0;
            String ayrilanSql =
                "SELECT id, ad_soyad, oda_no, atilma_nedeni, COALESCE(ayrilis_tarihi, kayit_tarihi) AS cikis_tarihi " +
                "FROM kullanicilar " +
                "WHERE rol = 'OGRENCI' AND (durum = 'ATILDI' OR ayrilis_tarihi IS NOT NULL) " +
                "AND COALESCE(ayrilis_tarihi, kayit_tarihi) >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                "ORDER BY cikis_tarihi DESC, id DESC";
            try (PreparedStatement ps = conn.prepareStatement(ayrilanSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (ayrilanSayisi > 0) ayrilanJson.append(",");
                    ayrilanSayisi++;
                    ayrilanJson.append("{")
                        .append("\"id\":").append(rs.getInt("id")).append(",")
                        .append("\"ad_soyad\":").append(DbHelper.quoteJson(rs.getString("ad_soyad"))).append(",")
                        .append("\"oda_no\":").append(DbHelper.quoteJson(rs.getString("oda_no"))).append(",")
                        .append("\"atilma_nedeni\":").append(DbHelper.quoteJson(rs.getString("atilma_nedeni"))).append(",")
                        .append("\"ayrilis_tarihi\":").append(DbHelper.formatTimestamp(rs.getTimestamp("cikis_tarihi")))
                        .append("}");
                }
            }
            ayrilanJson.append("]");

            return "{"
                + "\"donem\":\"Son 30 Gün\","
                + "\"toplamKantinCirosu\":" + DbHelper.formatDecimal(toplamCiro) + ","
                + "\"kantinSatisAnalizi\":" + kantinJson + ","
                + "\"aktiviteAnalizi\":{"
                +   "\"toplam_randevu\":" + toplamRandevu + ","
                +   "\"en_cok_tercih_edilen_masaj\":" + DbHelper.quoteJson(topMasaj) + ","
                +   "\"en_cok_tercih_edilen_masaj_sayisi\":" + topMasajSayisi + ","
                +   "\"alanlar\":" + alanlarJson
                + "},"
                + "\"izinOzeti\":{"
                +   "\"izin_alan_ogrenci_sayisi\":" + izinAlanOgrenci + ","
                +   "\"toplam_izin_sayisi\":" + toplamIzin + ","
                +   "\"onaylanan_izin\":" + onaylananIzin + ","
                +   "\"bekleyen_izin\":" + bekleyenIzin + ","
                +   "\"reddedilen_izin\":" + reddedilenIzin
                + "},"
                + "\"ogrenciHareketleri\":{"
                +   "\"yeni_kayit_sayisi\":" + yeniSayisi + ","
                +   "\"yeni_kayitlar\":" + yeniJson + ","
                +   "\"ayrilan_sayisi\":" + ayrilanSayisi + ","
                +   "\"ayrilanlar\":" + ayrilanJson
                + "}"
                + "}";
        }
    }

    public List<LogKaydi> getLoglar() throws SQLException {
        String sql = "SELECT id, islem, detay, tarih FROM log_kayitlari ORDER BY tarih DESC, id DESC LIMIT 100";
        List<LogKaydi> list = new ArrayList<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LogKaydi(
                    rs.getInt("id"),
                    rs.getString("islem"),
                    rs.getString("detay"),
                    rs.getTimestamp("tarih")
                ));
            }
        }
        return list;
    }

    private String menuJson(int id, String icerik, Timestamp tarih) {
        return "{"
            + "\"id\":" + id + ","
            + "\"menu_icerigi\":" + DbHelper.quoteJson(icerik) + ","
            + "\"guncelleme_tarihi\":" + DbHelper.formatTimestampOrNull(tarih)
            + "}";
    }
}
