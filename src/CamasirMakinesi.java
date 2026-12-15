import java.sql.Timestamp;

public class CamasirMakinesi {
    private int id;
    private String makineNo;
    private String makineTipi = "YIKAMA";
    private String durum;
    private String kullananAd;
    private String odaNo;
    private Timestamp bitisZamani;

    public CamasirMakinesi() {
    }

    public CamasirMakinesi(int id, String makineNo, String durum, String kullananAd, String odaNo, Timestamp bitisZamani) {
        this(id, makineNo, "YIKAMA", durum, kullananAd, odaNo, bitisZamani);
    }

    public CamasirMakinesi(int id, String makineNo, String makineTipi, String durum,
                           String kullananAd, String odaNo, Timestamp bitisZamani) {
        this.id = id;
        this.makineNo = makineNo;
        this.makineTipi = (makineTipi != null && !makineTipi.isBlank()) ? makineTipi : "YIKAMA";
        this.durum = durum;
        this.kullananAd = kullananAd;
        this.odaNo = odaNo;
        this.bitisZamani = bitisZamani;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMakineNo() {
        return makineNo;
    }

    public void setMakineNo(String makineNo) {
        this.makineNo = makineNo;
    }

    public String getMakineTipi() {
        return makineTipi;
    }

    public void setMakineTipi(String makineTipi) {
        this.makineTipi = (makineTipi != null && !makineTipi.isBlank()) ? makineTipi : "YIKAMA";
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getKullananAd() {
        return kullananAd;
    }

    public void setKullananAd(String kullananAd) {
        this.kullananAd = kullananAd;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public Timestamp getBitisZamani() {
        return bitisZamani;
    }

    public void setBitisZamani(Timestamp bitisZamani) {
        this.bitisZamani = bitisZamani;
    }

    public long getKalanDakika() {
        if (!"DOLU".equalsIgnoreCase(durum) || bitisZamani == null) {
            return 0;
        }
        long diffMs = bitisZamani.getTime() - System.currentTimeMillis();
        if (diffMs <= 0) {
            return 0;
        }
        return (long) Math.ceil(diffMs / 60000.0);
    }

    public String toJson() {
        return "{"
            + "\"id\":" + id + ","
            + "\"makine_no\":" + DbHelper.quoteJson(makineNo) + ","
            + "\"makine_tipi\":" + DbHelper.quoteJson(makineTipi) + ","
            + "\"durum\":" + DbHelper.quoteJson(durum) + ","
            + "\"kullanan_ad\":" + DbHelper.quoteJson(kullananAd) + ","
            + "\"oda_no\":" + DbHelper.quoteJson(odaNo) + ","
            + "\"bitis_zamani\":" + DbHelper.formatTimestampOrNull(bitisZamani) + ","
            + "\"kalan_dakika\":" + getKalanDakika()
            + "}";
    }
}
