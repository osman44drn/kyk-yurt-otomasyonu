import java.math.BigDecimal;

public abstract class Kullanici {
    private int id;
    private String tcNo;
    private String sifre;
    private String adSoyad;
    private String odaNo;
    private String rol;
    private BigDecimal bakiye = BigDecimal.ZERO;
    private String durum = "AKTIF";
    private String atilmaNedeni;

    public Kullanici() {
    }

    public Kullanici(int id, String tcNo, String sifre, String adSoyad, String odaNo, String rol) {
        this(id, tcNo, sifre, adSoyad, odaNo, rol, BigDecimal.ZERO, "AKTIF", null);
    }

    public Kullanici(int id, String tcNo, String sifre, String adSoyad, String odaNo, String rol, BigDecimal bakiye) {
        this(id, tcNo, sifre, adSoyad, odaNo, rol, bakiye, "AKTIF", null);
    }

    public Kullanici(int id, String tcNo, String sifre, String adSoyad, String odaNo, String rol,
                     BigDecimal bakiye, String durum, String atilmaNedeni) {
        this.id = id;
        this.tcNo = tcNo;
        this.sifre = sifre;
        this.adSoyad = adSoyad;
        this.odaNo = odaNo;
        this.rol = rol;
        this.bakiye = bakiye != null ? bakiye : BigDecimal.ZERO;
        this.durum = (durum != null && !durum.isBlank()) ? durum : "AKTIF";
        this.atilmaNedeni = atilmaNedeni;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTcNo() {
        return tcNo;
    }

    public void setTcNo(String tcNo) {
        this.tcNo = tcNo;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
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

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public BigDecimal getBakiye() {
        return bakiye;
    }

    public void setBakiye(BigDecimal bakiye) {
        this.bakiye = bakiye != null ? bakiye : BigDecimal.ZERO;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = (durum != null && !durum.isBlank()) ? durum : "AKTIF";
    }

    public String getAtilmaNedeni() {
        return atilmaNedeni;
    }

    public void setAtilmaNedeni(String atilmaNedeni) {
        this.atilmaNedeni = atilmaNedeni;
    }

    public abstract boolean isIdareci();

    public abstract String getPanelYolu();

    public abstract String getYetkiAciklamasi();

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"tc_no\":" + DbHelper.quoteJson(tcNo) + ","
            + "\"ad_soyad\":" + DbHelper.quoteJson(adSoyad) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
            + "\"rol\":" + DbHelper.quoteJson(rol) + ","
            + "\"bakiye\":" + DbHelper.formatDecimal(bakiye) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"atilma_nedeni\":" + DbHelper.quoteJson(atilmaNedeni) + ","
            + "\"panel_yolu\":" + DbHelper.quoteJson(getPanelYolu()) + ","
            + "\"yetki\":" + DbHelper.quoteJson(getYetkiAciklamasi())
            + "}";
    }
}
