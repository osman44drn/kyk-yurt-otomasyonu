import java.sql.Timestamp;

public class LogKaydi {
    private int id;
    private String islem;
    private String detay;
    private Timestamp tarih;

    public LogKaydi() {
    }

    public LogKaydi(int id, String islem, String detay, Timestamp tarih) {
        this.id = id;
        this.islem = islem;
        this.detay = detay;
        this.tarih = tarih;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIslem() {
        return islem;
    }

    public void setIslem(String islem) {
        this.islem = islem;
    }

    public String getDetay() {
        return detay;
    }

    public void setDetay(String detay) {
        this.detay = detay;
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
            + "\"islem\":" + DbHelper.quoteJson(islem) + ","
            + "\"detay\":" + DbHelper.quoteJson(detay) + ","
            + "\"tarih\":" + DbHelper.formatTimestamp(tarih)
            + "}";
    }
}
