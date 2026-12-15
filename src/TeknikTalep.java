import java.sql.Timestamp;

public class TeknikTalep {
    private int id;
    private int ogrenciId;
    private String ogrenciAd;
    private String odaNo;
    private String kategori;
    private String aciklama;
    private String durum;
    private Timestamp tarih;

    public TeknikTalep() {
    }

    public TeknikTalep(int id, int ogrenciId, String ogrenciAd, String odaNo,
                       String kategori, String aciklama, String durum, Timestamp tarih) {
        this.id = id;
        this.ogrenciId = ogrenciId;
        this.ogrenciAd = ogrenciAd;
        this.odaNo = odaNo;
        this.kategori = kategori;
        this.aciklama = aciklama;
        this.durum = durum;
        this.tarih = tarih;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOgrenciId() {
        return ogrenciId;
    }

    public void setOgrenciId(int ogrenciId) {
        this.ogrenciId = ogrenciId;
    }

    public String getOgrenciAd() {
        return ogrenciAd;
    }

    public void setOgrenciAd(String ogrenciAd) {
        this.ogrenciAd = ogrenciAd;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public Timestamp getTarih() {
        return tarih;
    }

    public void setTarih(Timestamp tarih) {
        this.tarih = tarih;
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"ogrenci_id\":" + ogrenciId + ","
            + "\"ogrenci_ad\":" + DbHelper.quoteJson(ogrenciAd) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
            + "\"kategori\":" + DbHelper.quoteJson(kategori) + ","
            + "\"aciklama\":" + DbHelper.quoteJson(aciklama) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
