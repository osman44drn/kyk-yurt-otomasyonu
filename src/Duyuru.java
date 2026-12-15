import java.sql.Timestamp;

public class Duyuru {
    private int id;
    private String baslik;
    private String icerik;
    private Timestamp tarih;

    public Duyuru() {
    }

    public Duyuru(int id, String baslik, String icerik, Timestamp tarih) {
        this.id = id;
        this.baslik = baslik;
        this.icerik = icerik;
        this.tarih = tarih;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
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
            + "\"baslik\":" + DbHelper.quoteJson(baslik) + ","
            + "\"icerik\":" + DbHelper.quoteJson(icerik) + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
