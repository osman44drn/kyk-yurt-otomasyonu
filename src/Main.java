import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    private static final Pattern KANTIN_ID_ROUTE = Pattern.compile("^/api/kantin/(\\d+)$");
    private static final Pattern TALEP_COZ_ROUTE = Pattern.compile("^/api/talepler/(\\d+)/coz$");
    private static final Pattern ASANSOR_ID_ROUTE = Pattern.compile("^/api/asansorler/(\\d+)$");
    private static final Pattern IZIN_ID_ROUTE = Pattern.compile("^/api/izinler/(\\d+)$");
    private static final Pattern DUYURU_ID_ROUTE = Pattern.compile("^/api/duyurular/(\\d+)$");
    private static final Pattern OGRENCI_ID_ROUTE = Pattern.compile("^/api/ogrenciler/(\\d+)$");
    private static final Pattern OGRENCI_AT_ROUTE = Pattern.compile("^/api/ogrenciler/(\\d+)/at$");
    private static final Pattern SIKAYET_IMZALA_ROUTE = Pattern.compile("^/api/sikayetler/(\\d+)/imzala$");
    private static final Pattern SIKAYET_DURUM_ROUTE = Pattern.compile("^/api/sikayetler/(\\d+)/durum$");
    private static final Pattern SOSYAL_ALAN_ID_ROUTE = Pattern.compile("^/api/sosyal-alanlar/(\\d+)$");
    private static final Pattern RANDEVU_ID_ROUTE = Pattern.compile("^/api/randevular/(\\d+)$");

    private final YurtManager manager;
    private final Path publicDir;

    public Main() {
        this.manager = new YurtManager();
        this.publicDir = Paths.get("public").toAbsolutePath().normalize();
    }

    public static void main(String[] args) throws IOException {
        int port = DbHelper.getEnvInt("PORT", 3000);
        Main app = new Main();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", app::handleRequest);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("KYK Erkek Öğrenci Yurdu Otomasyonu http://localhost:" + port + " adresinde çalışıyor");
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");

        String method = exchange.getRequestMethod().toUpperCase();
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getRawQuery();

        try {
            if ("POST".equals(method) && "/api/login".equals(path)) {
                String body = readBody(exchange);
                String tcNo = extractString(body, "tc_no");
                String sifre = extractString(body, "sifre");
                Kullanici kullanici = manager.girisYap(tcNo, sifre);
                sendJson(exchange, 200, kullanici.toJson());
                return;
            }

            if ("GET".equals(method) && "/api/kantin".equals(path)) {
                List<KantinUrunu> urunler = manager.getKantinUrunleri();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < urunler.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(urunler.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/kantin".equals(path)) {
                String body = readBody(exchange);
                String isim = extractString(body, "isim");
                BigDecimal fiyat = extractDecimal(body, "fiyat");
                Integer stokVal = extractInt(body, "stok");
                int stok = stokVal != null ? stokVal : 0;
                String gorselUrl = extractString(body, "gorsel_url");

                KantinUrunu urun = manager.kantinUrunEkle(isim, fiyat, stok, gorselUrl);
                sendJson(exchange, 201, urun.toJson());
                return;
            }

            Matcher kantinMatcher = KANTIN_ID_ROUTE.matcher(path);
            if ("DELETE".equals(method) && ("/api/kantin".equals(path) || kantinMatcher.matches())) {
                Integer id = null;
                if (kantinMatcher.matches()) {
                    id = Integer.parseInt(kantinMatcher.group(1));
                }
                if (id == null) {
                    String qId = getQueryParam(query, "id");
                    if (qId != null && qId.matches("\\d+")) {
                        id = Integer.parseInt(qId);
                    }
                }
                if (id == null) {
                    String body = readBody(exchange);
                    id = extractInt(body, "id");
                }
                if (id == null || id <= 0) {
                    sendJson(exchange, 400, errorJson("Geçerli bir ürün id zorunludur"));
                    return;
                }
                boolean deleted = manager.kantinUrunSil(id);
                if (!deleted) {
                    sendJson(exchange, 404, errorJson("Kantin ürünü bulunamadı"));
                } else {
                    sendJson(exchange, 200, "{\"silindi\":true,\"id\":" + id + "}");
                }
                return;
            }

            if ("GET".equals(method) && "/api/camasir".equals(path)) {
                List<CamasirMakinesi> list = manager.getCamasirMakineleri();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/camasir/baslat".equals(path)) {
                String body = readBody(exchange);
                Integer makineId = extractInt(body, "makine_id");
                if (makineId == null) {
                    makineId = extractInt(body, "id");
                }
                String makineNo = extractString(body, "makine_no");
                String kullananAd = extractString(body, "kullanan_ad");
                String odaNo = extractString(body, "oda_no");
                Integer sureVal = extractInt(body, "sure_dakika");
                int sureDakika = sureVal != null ? sureVal : 45;

                CamasirMakinesi updated = manager.camasirBaslat(makineId, makineNo, kullananAd, odaNo, sureDakika);
                sendJson(exchange, 200, updated.toJson());
                return;
            }

            if ("GET".equals(method) && "/api/talepler".equals(path)) {
                String qOgr = getQueryParam(query, "ogrenci_id");
                Integer ogrenciId = (qOgr != null && qOgr.matches("\\d+")) ? Integer.parseInt(qOgr) : null;
                List<TeknikTalep> list = manager.getTeknikTalepler(ogrenciId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/talepler".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenci_id");
                String odaNo = extractString(body, "oda_no");
                String kategori = extractString(body, "kategori");
                String aciklama = extractString(body, "aciklama");

                TeknikTalep talep = manager.teknikTalepOlustur(ogrenciId, odaNo, kategori, aciklama);
                sendJson(exchange, 201, talep.toJson());
                return;
            }

            Matcher talepMatcher = TALEP_COZ_ROUTE.matcher(path);
            if ("PUT".equals(method) && talepMatcher.matches()) {
                int talepId = Integer.parseInt(talepMatcher.group(1));
                TeknikTalep updated = manager.teknikTalepCoz(talepId);
                if (updated == null) {
                    sendJson(exchange, 404, errorJson("Teknik talep bulunamadı"));
                } else {
                    sendJson(exchange, 200, updated.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/menu".equals(path)) {
                sendJson(exchange, 200, manager.getGununMenusuJson());
                return;
            }

            if ("POST".equals(method) && "/api/menu".equals(path)) {
                String body = readBody(exchange);
                String menuIcerigi = extractString(body, "menu_icerigi");
                sendJson(exchange, 200, manager.gununMenusuGuncelle(menuIcerigi));
                return;
            }

            if ("GET".equals(method) && "/api/ogrenciler".equals(path)) {
                List<Ogrenci> list = manager.getOgrenciler();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/kantin/satin-al".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) {
                    ogrenciId = extractInt(body, "ogrenci_id");
                }
                Integer urunId = extractInt(body, "urunId");
                if (urunId == null) {
                    urunId = extractInt(body, "urun_id");
                }
                sendJson(exchange, 200, manager.kantinSatinAl(ogrenciId, urunId));
                return;
            }

            if ("GET".equals(method) && "/api/siparisler".equals(path)) {
                String qOgr = getQueryParam(query, "ogrenciId");
                if (qOgr == null || qOgr.isEmpty()) {
                    qOgr = getQueryParam(query, "ogrenci_id");
                }
                Integer ogrenciId = (qOgr != null && qOgr.matches("\\d+")) ? Integer.parseInt(qOgr) : null;
                List<KantinSiparisi> list = manager.getSiparisler(ogrenciId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/bakiye/yukle".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) {
                    ogrenciId = extractInt(body, "ogrenci_id");
                }
                String tcNo = extractString(body, "tcNo");
                if (tcNo == null) {
                    tcNo = extractString(body, "tc_no");
                }
                BigDecimal tutar = extractDecimal(body, "tutar");
                if (tutar == null) {
                    tutar = extractDecimal(body, "miktar");
                }
                sendJson(exchange, 200, manager.bakiyeYukle(ogrenciId, tcNo, tutar));
                return;
            }

            if ("POST".equals(method) && "/api/bakiye/banka-yukle".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) {
                    ogrenciId = extractInt(body, "ogrenci_id");
                }
                BigDecimal tutar = extractDecimal(body, "tutar");
                if (tutar == null) {
                    tutar = extractDecimal(body, "miktar");
                }
                sendJson(exchange, 200, manager.bankadanBakiyeYukle(ogrenciId, tutar));
                return;
            }

            if ("GET".equals(method) && "/api/yemekhane/takvim".equals(path)) {
                List<YemekTakvimi> list = manager.getYemekhaneTakvimi();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/yemekhane/guncelle".equals(path)) {
                String body = readBody(exchange);
                String tarih = extractString(body, "tarih");
                String kahvalti = extractString(body, "kahvalti");
                String aksamYemegi = extractString(body, "aksam_yemegi");
                if (aksamYemegi == null) {
                    aksamYemegi = extractString(body, "aksamYemegi");
                }
                YemekTakvimi updated = manager.yemekhaneGuncelle(tarih, kahvalti, aksamYemegi);
                sendJson(exchange, 200, updated.toJson());
                return;
            }

            if ("GET".equals(method) && "/api/asansorler".equals(path)) {
                List<Asansor> list = manager.getAsansorler();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            Matcher asansorMatcher = ASANSOR_ID_ROUTE.matcher(path);
            if ("PUT".equals(method) && asansorMatcher.matches()) {
                int id = Integer.parseInt(asansorMatcher.group(1));
                String body = readBody(exchange);
                String durum = extractString(body, "durum");
                String aciklama = extractString(body, "aciklama");
                Asansor updated = manager.asansorDurumGuncelle(id, durum, aciklama);
                if (updated == null) {
                    sendJson(exchange, 404, errorJson("Asansör bulunamadı"));
                } else {
                    sendJson(exchange, 200, updated.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/yoklama/ozet".equals(path)) {
                sendJson(exchange, 200, manager.getYoklamaOzetiJson());
                return;
            }

            if ("POST".equals(method) && "/api/yoklama/turnike".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) {
                    ogrenciId = extractInt(body, "ogrenci_id");
                }
                String islemTipi = extractString(body, "islemTipi");
                if (islemTipi == null) {
                    islemTipi = extractString(body, "islem_tipi");
                }
                sendJson(exchange, 200, manager.turnikeIslem(ogrenciId, islemTipi));
                return;
            }

            if ("GET".equals(method) && "/api/izinler".equals(path)) {
                String qOgr = getQueryParam(query, "ogrenciId");
                if (qOgr == null || qOgr.isEmpty()) {
                    qOgr = getQueryParam(query, "ogrenci_id");
                }
                Integer ogrenciId = (qOgr != null && qOgr.matches("\\d+")) ? Integer.parseInt(qOgr) : null;
                List<IzinTalebi> list = manager.getIzinTalepleri(ogrenciId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/izinler".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) {
                    ogrenciId = extractInt(body, "ogrenci_id");
                }
                String baslangic = extractString(body, "baslangicTarihi");
                if (baslangic == null) {
                    baslangic = extractString(body, "baslangic_tarihi");
                }
                String bitis = extractString(body, "bitisTarihi");
                if (bitis == null) {
                    bitis = extractString(body, "bitis_tarihi");
                }
                String yer = extractString(body, "gidecegiYer");
                if (yer == null) {
                    yer = extractString(body, "gidecegi_yer");
                }
                IzinTalebi created = manager.izinTalebiOlustur(ogrenciId, baslangic, bitis, yer);
                sendJson(exchange, 201, created.toJson());
                return;
            }

            Matcher izinMatcher = IZIN_ID_ROUTE.matcher(path);
            if ("PUT".equals(method) && izinMatcher.matches()) {
                int id = Integer.parseInt(izinMatcher.group(1));
                String body = readBody(exchange);
                String durum = extractString(body, "durum");
                IzinTalebi updated = manager.izinDurumGuncelle(id, durum);
                if (updated == null) {
                    sendJson(exchange, 404, errorJson("İzin talebi bulunamadı"));
                } else {
                    sendJson(exchange, 200, updated.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/duyurular".equals(path)) {
                List<Duyuru> list = manager.getDuyurular();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/duyurular".equals(path)) {
                String body = readBody(exchange);
                String baslik = extractString(body, "baslik");
                String icerik = extractString(body, "icerik");
                Duyuru created = manager.duyuruEkle(baslik, icerik);
                sendJson(exchange, 201, created.toJson());
                return;
            }

            Matcher duyuruMatcher = DUYURU_ID_ROUTE.matcher(path);
            if ("DELETE".equals(method) && duyuruMatcher.matches()) {
                int id = Integer.parseInt(duyuruMatcher.group(1));
                boolean deleted = manager.duyuruSil(id);
                if (!deleted) {
                    sendJson(exchange, 404, errorJson("Duyuru bulunamadı"));
                } else {
                    sendJson(exchange, 200, "{\"silindi\":true,\"id\":" + id + "}");
                }
                return;
            }

            if ("POST".equals(method) && "/api/ogrenciler".equals(path)) {
                String body = readBody(exchange);
                String adSoyad = extractString(body, "ad_soyad");
                if (adSoyad == null) adSoyad = extractString(body, "adSoyad");
                String tcNo = extractString(body, "tc_no");
                if (tcNo == null) tcNo = extractString(body, "tcNo");
                String sifre = extractString(body, "sifre");
                String odaNo = extractString(body, "oda_no");
                if (odaNo == null) odaNo = extractString(body, "odaNo");
                BigDecimal bakiye = extractDecimal(body, "bakiye");
                Ogrenci created = manager.ogrenciKaydet(adSoyad, tcNo, sifre, odaNo, bakiye);
                sendJson(exchange, 201, created.toJson());
                return;
            }

            Matcher ogrenciIdMatcher = OGRENCI_ID_ROUTE.matcher(path);
            if ("DELETE".equals(method) && ogrenciIdMatcher.matches()) {
                int id = Integer.parseInt(ogrenciIdMatcher.group(1));
                boolean deleted = manager.ogrenciSil(id);
                if (!deleted) {
                    sendJson(exchange, 404, errorJson("Öğrenci bulunamadı"));
                } else {
                    sendJson(exchange, 200, "{\"silindi\":true,\"id\":" + id + "}");
                }
                return;
            }

            Matcher ogrenciAtMatcher = OGRENCI_AT_ROUTE.matcher(path);
            if ("PUT".equals(method) && ogrenciAtMatcher.matches()) {
                int id = Integer.parseInt(ogrenciAtMatcher.group(1));
                String body = readBody(exchange);
                String neden = extractString(body, "neden");
                Ogrenci expelled = manager.ogrenciYurttanAt(id, neden);
                if (expelled == null) {
                    sendJson(exchange, 404, errorJson("Öğrenci bulunamadı"));
                } else {
                    sendJson(exchange, 200, expelled.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/sikayetler".equals(path)) {
                String qOgr = getQueryParam(query, "ogrenciId");
                if (qOgr == null || qOgr.isEmpty()) {
                    qOgr = getQueryParam(query, "ogrenci_id");
                }
                Integer ogrenciId = (qOgr != null && qOgr.matches("\\d+")) ? Integer.parseInt(qOgr) : null;
                List<Sikayet> list = manager.getSikayetler(ogrenciId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/sikayetler".equals(path)) {
                String body = readBody(exchange);
                Integer baslatanId = extractInt(body, "baslatanId");
                if (baslatanId == null) baslatanId = extractInt(body, "baslatan_id");
                Integer hedefId = extractInt(body, "sikayetEdilenId");
                if (hedefId == null) hedefId = extractInt(body, "sikayet_edilen_id");
                String neden = extractString(body, "neden");
                Sikayet created = manager.sikayetBaslat(baslatanId, hedefId, neden);
                sendJson(exchange, 201, created.toJson());
                return;
            }

            Matcher sikayetImzaMatcher = SIKAYET_IMZALA_ROUTE.matcher(path);
            if ("POST".equals(method) && sikayetImzaMatcher.matches()) {
                int sikayetId = Integer.parseInt(sikayetImzaMatcher.group(1));
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) ogrenciId = extractInt(body, "ogrenci_id");
                Sikayet updated = manager.sikayetImzala(sikayetId, ogrenciId);
                if (updated == null) {
                    sendJson(exchange, 404, errorJson("Şikayet bulunamadı"));
                } else {
                    sendJson(exchange, 200, updated.toJson());
                }
                return;
            }

            Matcher sikayetDurumMatcher = SIKAYET_DURUM_ROUTE.matcher(path);
            if ("PUT".equals(method) && sikayetDurumMatcher.matches()) {
                int sikayetId = Integer.parseInt(sikayetDurumMatcher.group(1));
                String body = readBody(exchange);
                String durum = extractString(body, "durum");
                Sikayet updated = manager.sikayetDurumGuncelle(sikayetId, durum);
                if (updated == null) {
                    sendJson(exchange, 404, errorJson("Şikayet bulunamadı"));
                } else {
                    sendJson(exchange, 200, updated.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/sosyal-alanlar".equals(path)) {
                List<SosyalAlan> list = manager.getSosyalAlanlar();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            Matcher sosyalAlanMatcher = SOSYAL_ALAN_ID_ROUTE.matcher(path);
            if ("PUT".equals(method) && sosyalAlanMatcher.matches()) {
                int id = Integer.parseInt(sosyalAlanMatcher.group(1));
                String body = readBody(exchange);
                String durum = extractString(body, "durum");
                SosyalAlan updated = manager.sosyalAlanDurumGuncelle(id, durum);
                if (updated == null) {
                    sendJson(exchange, 404, errorJson("Sosyal alan bulunamadı"));
                } else {
                    sendJson(exchange, 200, updated.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/randevular".equals(path)) {
                String qOgr = getQueryParam(query, "ogrenciId");
                if (qOgr == null || qOgr.isEmpty()) {
                    qOgr = getQueryParam(query, "ogrenci_id");
                }
                Integer ogrenciId = (qOgr != null && qOgr.matches("\\d+")) ? Integer.parseInt(qOgr) : null;
                List<Randevu> list = manager.getRandevular(ogrenciId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(list.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("POST".equals(method) && "/api/randevular".equals(path)) {
                String body = readBody(exchange);
                Integer ogrenciId = extractInt(body, "ogrenciId");
                if (ogrenciId == null) ogrenciId = extractInt(body, "ogrenci_id");
                Integer alanId = extractInt(body, "alanId");
                if (alanId == null) alanId = extractInt(body, "alan_id");
                String tarih = extractString(body, "tarih");
                String saatDilimi = extractString(body, "saatDilimi");
                if (saatDilimi == null) saatDilimi = extractString(body, "saat_dilimi");
                String hizmetDetayi = extractString(body, "hizmetDetayi");
                if (hizmetDetayi == null) hizmetDetayi = extractString(body, "hizmet_detayi");
                Randevu created = manager.randevuOlustur(ogrenciId, alanId, tarih, saatDilimi, hizmetDetayi);
                sendJson(exchange, 201, created.toJson());
                return;
            }

            Matcher randevuIdMatcher = RANDEVU_ID_ROUTE.matcher(path);
            if ("DELETE".equals(method) && randevuIdMatcher.matches()) {
                int id = Integer.parseInt(randevuIdMatcher.group(1));
                Randevu cancelled = manager.randevuIptalEt(id);
                if (cancelled == null) {
                    sendJson(exchange, 404, errorJson("Randevu bulunamadı"));
                } else {
                    sendJson(exchange, 200, cancelled.toJson());
                }
                return;
            }

            if ("GET".equals(method) && "/api/rapor/aylik".equals(path)) {
                sendJson(exchange, 200, manager.getAylikRaporJson());
                return;
            }

            if ("GET".equals(method) && "/api/loglar".equals(path)) {
                List<LogKaydi> logs = manager.getLoglar();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < logs.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(logs.get(i).toJson());
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("GET".equals(method) && !path.startsWith("/api/")) {
                String clean = path.equals("/") ? "index.html" : path.substring(1);
                Path candidate = publicDir.resolve(clean).normalize();
                if (candidate.startsWith(publicDir) && Files.isRegularFile(candidate)) {
                    sendFile(exchange, candidate, guessContentType(candidate.getFileName().toString()));
                    return;
                }
                if (!clean.contains(".")) {
                    Path htmlCandidate = publicDir.resolve(clean + ".html").normalize();
                    if (htmlCandidate.startsWith(publicDir) && Files.isRegularFile(htmlCandidate)) {
                        sendFile(exchange, htmlCandidate, "text/html; charset=utf-8");
                        return;
                    }
                }
            }

            sendJson(exchange, 404, errorJson("Endpoint bulunamadı"));
        } catch (YurtManager.ApiException ex) {
            sendJson(exchange, ex.getStatusCode(), errorJson(ex.getMessage()));
        } catch (Exception ex) {
            sendJson(exchange, 500, errorJson("Sunucu hatası: " + ex.getMessage()));
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private Integer extractInt(String json, String field) {
        if (json == null || json.isBlank()) {
            return null;
        }
        Matcher m = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"?(\\d+)\"?").matcher(json);
        if (!m.find()) {
            return null;
        }
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal extractDecimal(String json, String field) {
        if (json == null || json.isBlank()) {
            return null;
        }
        Matcher m = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"?(-?\\d+(?:\\.\\d+)?)\"?").matcher(json);
        if (!m.find()) {
            return null;
        }
        try {
            return new BigDecimal(m.group(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String extractString(String json, String field) {
        if (json == null || json.isBlank()) {
            return null;
        }
        Matcher m = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(json);
        if (!m.find()) {
            return null;
        }
        String raw = m.group(1);
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                switch (next) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    default -> sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String getQueryParam(String rawQuery, String key) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                if (key.equals(k)) {
                    return URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    private String errorJson(String msg) {
        return "{\"error\":" + DbHelper.quoteJson(msg) + "}";
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendFile(HttpExchange exchange, Path file, String contentType) throws IOException {
        if (!Files.isRegularFile(file)) {
            sendJson(exchange, 404, errorJson("Dosya bulunamadı"));
            return;
        }
        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String guessContentType(String name) {
        String lower = name.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".json")) return "application/json; charset=utf-8";
        if (lower.endsWith(".svg")) return "image/svg+xml; charset=utf-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }
}
