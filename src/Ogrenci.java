import java.math.BigDecimal;

public class Ogrenci extends Kullanici {
    private boolean yurttaMi = true;

    public Ogrenci() {
        setRol("OGRENCI");
        setBakiye(BigDecimal.valueOf(500.00));
    }

    public Ogrenci(int id, String tcNo, String sifre, String adSoyad, String odaNo) {
        super(id, tcNo, sifre, adSoyad, odaNo, "OGRENCI", BigDecimal.valueOf(500.00), "AKTIF", null);
    }

    public Ogrenci(int id, String tcNo, String sifre, String adSoyad, String odaNo, BigDecimal bakiye) {
        super(id, tcNo, sifre, adSoyad, odaNo, "OGRENCI", bakiye, "AKTIF", null);
    }

    public Ogrenci(int id, String tcNo, String sifre, String adSoyad, String odaNo,
                   BigDecimal bakiye, boolean yurttaMi) {
        super(id, tcNo, sifre, adSoyad, odaNo, "OGRENCI", bakiye, "AKTIF", null);
        this.yurttaMi = yurttaMi;
    }

    public Ogrenci(int id, String tcNo, String sifre, String adSoyad, String odaNo,
                   BigDecimal bakiye, boolean yurttaMi, String durum, String atilmaNedeni) {
        super(id, tcNo, sifre, adSoyad, odaNo, "OGRENCI", bakiye, durum, atilmaNedeni);
        this.yurttaMi = yurttaMi;
    }

    public boolean isYurttaMi() {
        return yurttaMi;
    }

    public void setYurttaMi(boolean yurttaMi) {
        this.yurttaMi = yurttaMi;
    }

    @Override
    public boolean isIdareci() {
        return false;
    }

    @Override
    public String getPanelYolu() {
        return "/ogrenci";
    }

    @Override
    public String getYetkiAciklamasi() {
        return "Öğrenci Yetkisi";
    }

    @Override
    public String toJson() {
        return "{"
            + "\"id\":" + getId() + ","
            + "\"tc_no\":" + DbHelper.quoteJson(getTcNo()) + ","
            + "\"ad_soyad\":" + DbHelper.quoteJson(getAdSoyad()) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(getOdaNo()) + ","
            + "\"rol\":" + DbHelper.quoteJson(getRol()) + ","
            + "\"bakiye\":" + DbHelper.formatDecimal(getBakiye()) + ","
            + "\"yurtta_mi\":" + yurttaMi + ","
            + "\"durum\":" + DbHelper.quoteJson(getDurum()) + ","
            + "\"atilma_nedeni\":" + DbHelper.quoteJson(getAtilmaNedeni()) + ","
            + "\"panel_yolu\":" + DbHelper.quoteJson(getPanelYolu()) + ","
            + "\"yetki\":" + DbHelper.quoteJson(getYetkiAciklamasi())
            + "}";
    }
}
