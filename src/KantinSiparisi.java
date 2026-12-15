import java.math.BigDecimal;
import java.sql.Timestamp;

public class KantinSiparisi {
    private int id;
    private int ogrenciId;
    private String ogrenciAd;
    private String odaNo;
    private Integer urunId;
    private String urunAdi;
    private BigDecimal fiyat;
    private Timestamp tarih;

    public KantinSiparisi() {
    }

    public KantinSiparisi(int id, int ogrenciId, String ogrenciAd, String odaNo,
                          Integer urunId, String urunAdi, BigDecimal fiyat, Timestamp tarih) {
        this.id = id;
        this.ogrenciId = ogrenciId;
        this.ogrenciAd = ogrenciAd;
        this.odaNo = odaNo;
        this.urunId = urunId;
        this.urunAdi = urunAdi;
        this.fiyat = fiyat;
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

    public Integer getUrunId() {
        return urunId;
    }

    public void setUrunId(Integer urunId) {
        this.urunId = urunId;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public void setUrunAdi(String urunAdi) {
        this.urunAdi = urunAdi;
    }

    public BigDecimal getFiyat() {
        return fiyat;
    }

    public void setFiyat(BigDecimal fiyat) {
        this.fiyat = fiyat;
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
            + "\"urun_id\":" + (urunId != null ? urunId : "null") + ","
            + "\"urun_adi\":" + DbHelper.quoteJson(urunAdi) + ","
            + "\"fiyat\":" + DbHelper.formatDecimal(fiyat) + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
