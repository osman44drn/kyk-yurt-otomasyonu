public class Asansor {
    private int id;
    private String asansorAdi;
    private String blok;
    private String durum;
    private String aciklama;

    public Asansor() {
    }

    public Asansor(int id, String asansorAdi, String blok, String durum, String aciklama) {
        this.id = id;
        this.asansorAdi = asansorAdi;
        this.blok = blok;
        this.durum = durum;
        this.aciklama = aciklama;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAsansorAdi() {
        return asansorAdi;
    }

    public void setAsansorAdi(String asansorAdi) {
        this.asansorAdi = asansorAdi;
    }

    public String getBlok() {
        return blok;
    }

    public void setBlok(String blok) {
        this.blok = blok;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"asansor_adi\":" + DbHelper.quoteJson(asansorAdi) + ","
            + "\"blok\":" + DbHelper.quoteJson(blok) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"aciklama\":" + DbHelper.quoteJson(aciklama)
            + "}";
    }
}
