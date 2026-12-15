public class YemekTakvimi {
    private int id;
    private String tarih;
    private String kahvalti;
    private String aksamYemegi;

    public YemekTakvimi() {
    }

    public YemekTakvimi(int id, String tarih, String kahvalti, String aksamYemegi) {
        this.id = id;
        this.tarih = tarih;
        this.kahvalti = kahvalti;
        this.aksamYemegi = aksamYemegi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public String getKahvalti() {
        return kahvalti;
    }

    public void setKahvalti(String kahvalti) {
        this.kahvalti = kahvalti;
    }

    public String getAksamYemegi() {
        return aksamYemegi;
    }

    public void setAksamYemegi(String aksamYemegi) {
        this.aksamYemegi = aksamYemegi;
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"tarih\":" + DbHelper.quoteJson(tarih) + ","
            + "\"kahvalti\":" + DbHelper.quoteJson(kahvalti) + ","
            + "\"aksam_yemegi\":" + DbHelper.quoteJson(aksamYemegi)
            + "}";
    }
}
