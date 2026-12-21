package id.ac.polinema.sipasti.model.layanan;

import java.math.BigDecimal;

public class LayananReguler implements Layanan {
    @Override
    public String getNama() { return "Reguler"; }

    @Override
    public BigDecimal getBiayaTambahan() { return BigDecimal.ZERO; }

    @Override
    public BigDecimal hitungTotalBiaya(BigDecimal jasa, BigDecimal sparepart) {
        return jasa.add(sparepart);
    }
}
