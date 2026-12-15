import java.sql.Timestamp;

public class Randevu {
    private int id;
    private int ogrenciId;
    private String adSoyad;
    private String odaNo;
    private int alanId;
    private String alanAdi;
    private String tarih;
    private String saatDilimi;
    private String hizmetDetayi;
    private String durum;
    private Timestamp olusturmaTarihi;

    public Randevu() {
    }

    public Randevu(int id, int ogrenciId, String adSoyad, String odaNo, int alanId, String alanAdi,
                   String tarih, String saatDilimi, String hizmetDetayi, String durum,
                   Timestamp olusturmaTarihi) {
        this.id = id;
        this.ogrenciId = ogrenciId;
        this.adSoyad = adSoyad;
        this.odaNo = odaNo;
        this.alanId = alanId;
        this.alanAdi = alanAdi;
        this.tarih = tarih;
        this.saatDilimi = saatDilimi;
        this.hizmetDetayi = hizmetDetayi;
        this.durum = durum;
        this.olusturmaTarihi = olusturmaTarihi;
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

    public int getAlanId() {
        return alanId;
    }

    public void setAlanId(int alanId) {
        this.alanId = alanId;
    }

    public String getAlanAdi() {
        return alanAdi;
    }

    public void setAlanAdi(String alanAdi) {
        this.alanAdi = alanAdi;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public String getSaatDilimi() {
        return saatDilimi;
    }

    public void setSaatDilimi(String saatDilimi) {
        this.saatDilimi = saatDilimi;
    }

    public String getHizmetDetayi() {
        return hizmetDetayi;
    }

    public void setHizmetDetayi(String hizmetDetayi) {
        this.hizmetDetayi = hizmetDetayi;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public Timestamp getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    public void setOlusturmaTarihi(Timestamp olusturmaTarihi) {
        this.olusturmaTarihi = olusturmaTarihi;
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"ogrenci_id\":" + ogrenciId + ","
            + "\"ad_soyad\":" + DbHelper.quoteJson(adSoyad) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
            + "\"alan_id\":" + alanId + ","
            + "\"alan_adi\":" + DbHelper.quoteJson(alanAdi) + ","
            + "\"tarih\":" + DbHelper.quoteJson(tarih) + ","
            + "\"saat_dilimi\":" + DbHelper.quoteJson(saatDilimi) + ","
            + "\"hizmet_detayi\":" + DbHelper.quoteJson(hizmetDetayi) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"olusturma_tarihi\":" + DbHelper.formatTimestamp(olusturmaTarihi)
            + "}";
    }
}
