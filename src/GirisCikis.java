import java.sql.Timestamp;

public class GirisCikis {
    private int id;
    private int ogrenciId;
    private String adSoyad;
    private String odaNo;
    private String islemTipi;
    private boolean gecGiris;
    private Timestamp tarih;

    public GirisCikis() {
    }

    public GirisCikis(int id, int ogrenciId, String adSoyad, String odaNo,
                      String islemTipi, boolean gecGiris, Timestamp tarih) {
        this.id = id;
        this.ogrenciId = ogrenciId;
        this.adSoyad = adSoyad;
        this.odaNo = odaNo;
        this.islemTipi = islemTipi;
        this.gecGiris = gecGiris;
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

    public String getIslemTipi() {
        return islemTipi;
    }

    public void setIslemTipi(String islemTipi) {
        this.islemTipi = islemTipi;
    }

    public boolean isGecGiris() {
        return gecGiris;
    }

    public void setGecGiris(boolean gecGiris) {
        this.gecGiris = gecGiris;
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
            + "\"islem_tipi\":" + DbHelper.quoteJson(islemTipi) + ","
            + "\"gec_giris\":" + gecGiris + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
