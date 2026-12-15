import java.math.BigDecimal;

public class KantinUrunu {
    private int id;
    private String isim;
    private BigDecimal fiyat;
    private int stok;
    private String gorselUrl;

    public KantinUrunu() {
    }

    public KantinUrunu(int id, String isim, BigDecimal fiyat, int stok, String gorselUrl) {
        this.id = id;
        this.isim = isim;
        this.fiyat = fiyat;
        this.stok = stok;
        this.gorselUrl = gorselUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIsim() {
        return isim;
    }

    public void setIsim(String isim) {
        this.isim = isim;
    }

    public BigDecimal getFiyat() {
        return fiyat;
    }

    public void setFiyat(BigDecimal fiyat) {
        this.fiyat = fiyat;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getGorselUrl() {
        return gorselUrl;
    }

    public void setGorselUrl(String gorselUrl) {
        this.gorselUrl = gorselUrl;
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"isim\":" + DbHelper.quoteJson(isim) + ","
            + "\"fiyat\":" + DbHelper.formatDecimal(fiyat) + ","
            + "\"stok\":" + stok + ","
            + "\"gorsel_url\":" + DbHelper.quoteJson(gorselUrl)
            + "}";
    }
}
