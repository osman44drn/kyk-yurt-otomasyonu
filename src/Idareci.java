import java.math.BigDecimal;

public class Idareci extends Kullanici {

    public Idareci() {
        setRol("IDARE");
    }

    public Idareci(int id, String tcNo, String sifre, String adSoyad, String odaNo) {
        super(id, tcNo, sifre, adSoyad, odaNo, "IDARE", BigDecimal.ZERO);
    }

    public Idareci(int id, String tcNo, String sifre, String adSoyad, String odaNo, BigDecimal bakiye) {
        super(id, tcNo, sifre, adSoyad, odaNo, "IDARE", bakiye);
    }

    @Override
    public boolean isIdareci() {
        return true;
    }

    @Override
    public String getPanelYolu() {
        return "/idare";
    }

    @Override
    public String getYetkiAciklamasi() {
        return "Yurt İdaresi Yetkisi";
    }
}
