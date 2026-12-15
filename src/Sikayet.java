import java.sql.Timestamp;

public class Sikayet {
    private int id;
    private int sikayetEdilenId;
    private String sikayetEdilenAd;
    private String odaNo;
    private String neden;
    private int baslatanId;
    private String baslatanAd;
    private int imzaSayisi;
    private String durum;
    private Timestamp tarih;
    private boolean imzaladiMi;

    public Sikayet() {
    }

    public Sikayet(int id, int sikayetEdilenId, String sikayetEdilenAd, String odaNo, String neden,
                   int baslatanId, String baslatanAd, int imzaSayisi, String durum,
                   Timestamp tarih, boolean imzaladiMi) {
        this.id = id;
        this.sikayetEdilenId = sikayetEdilenId;
        this.sikayetEdilenAd = sikayetEdilenAd;
        this.odaNo = odaNo;
        this.neden = neden;
        this.baslatanId = baslatanId;
        this.baslatanAd = baslatanAd;
        this.imzaSayisi = imzaSayisi;
        this.durum = durum;
        this.tarih = tarih;
        this.imzaladiMi = imzaladiMi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSikayetEdilenId() {
        return sikayetEdilenId;
    }

    public void setSikayetEdilenId(int sikayetEdilenId) {
        this.sikayetEdilenId = sikayetEdilenId;
    }

    public String getSikayetEdilenAd() {
        return sikayetEdilenAd;
    }

    public void setSikayetEdilenAd(String sikayetEdilenAd) {
        this.sikayetEdilenAd = sikayetEdilenAd;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public String getNeden() {
        return neden;
    }

    public void setNeden(String neden) {
        this.neden = neden;
    }

    public int getBaslatanId() {
        return baslatanId;
    }

    public void setBaslatanId(int baslatanId) {
        this.baslatanId = baslatanId;
    }

    public String getBaslatanAd() {
        return baslatanAd;
    }

    public void setBaslatanAd(String baslatanAd) {
        this.baslatanAd = baslatanAd;
    }

    public int getImzaSayisi() {
        return imzaSayisi;
    }

    public void setImzaSayisi(int imzaSayisi) {
        this.imzaSayisi = imzaSayisi;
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

    public boolean isImzaladiMi() {
        return imzaladiMi;
    }

    public void setImzaladiMi(boolean imzaladiMi) {
        this.imzaladiMi = imzaladiMi;
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"sikayet_edilen_id\":" + sikayetEdilenId + ","
            + "\"sikayet_edilen_ad\":" + DbHelper.quoteJson(sikayetEdilenAd) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
            + "\"neden\":" + DbHelper.quoteJson(neden) + ","
            + "\"baslatan_id\":" + baslatanId + ","
            + "\"baslatan_ad\":" + DbHelper.quoteJson(baslatanAd) + ","
            + "\"imza_sayisi\":" + imzaSayisi + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"imzaladi_mi\":" + imzaladiMi + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
