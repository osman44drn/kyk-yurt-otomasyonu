import java.sql.Timestamp;

public class IzinTalebi {
    private int id;
    private int ogrenciId;
    private String adSoyad;
    private String odaNo;
    private String baslangicTarihi;
    private String bitisTarihi;
    private String gidecegiYer;
    private String durum;
    private Timestamp tarih;

    public IzinTalebi() {
    }

    public IzinTalebi(int id, int ogrenciId, String adSoyad, String odaNo,
                      String baslangicTarihi, String bitisTarihi, String gidecegiYer,
                      String durum, Timestamp tarih) {
        this.id = id;
        this.ogrenciId = ogrenciId;
        this.adSoyad = adSoyad;
        this.odaNo = odaNo;
        this.baslangicTarihi = baslangicTarihi;
        this.bitisTarihi = bitisTarihi;
        this.gidecegiYer = gidecegiYer;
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

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public String getBaslangicTarihi() {
        return baslangicTarihi;
    }

    public void setBaslangicTarihi(String baslangicTarihi) {
        this.baslangicTarihi = baslangicTarihi;
    }

    public String getBitisTarihi() {
        return bitisTarihi;
    }

    public void setBitisTarihi(String bitisTarihi) {
        this.bitisTarihi = bitisTarihi;
    }

    public String getGidecegiYer() {
        return gidecegiYer;
    }

    public void setGidecegiYer(String gidecegiYer) {
        this.gidecegiYer = gidecegiYer;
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
            + "\"ad_soyad\":" + DbHelper.quoteJson(adSoyad) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
            + "\"baslangic_tarihi\":" + DbHelper.quoteJson(baslangicTarihi) + ","
            + "\"bitis_tarihi\":" + DbHelper.quoteJson(bitisTarihi) + ","
            + "\"gidecegi_yer\":" + DbHelper.quoteJson(gidecegiYer) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
