public class SosyalAlan {
    private int id;
    private String alanAdi;
    private int kapasite;
    private String aciklama;
    private String durum;

    public SosyalAlan() {
    }

    public SosyalAlan(int id, String alanAdi, int kapasite, String aciklama, String durum) {
        this.id = id;
        this.alanAdi = alanAdi;
        this.kapasite = kapasite;
        this.aciklama = aciklama;
        this.durum = durum;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAlanAdi() {
        return alanAdi;
    }

    public void setAlanAdi(String alanAdi) {
        this.alanAdi = alanAdi;
    }

    public int getKapasite() {
        return kapasite;
    }

    public void setKapasite(int kapasite) {
        this.kapasite = kapasite;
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

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"alan_adi\":" + DbHelper.quoteJson(alanAdi) + ","
            + "\"kapasite\":" + kapasite + ","
            + "\"aciklama\":" + DbHelper.quoteJson(aciklama) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum)
            + "}";
    }
}
