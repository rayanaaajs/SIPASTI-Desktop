package id.ac.polinema.sipasti.model.layanan;

import java.math.BigDecimal;

public class LayananExpress implements Layanan {

    private static final BigDecimal BIAYA_TAMBAHAN = new BigDecimal("50000");

    @Override
    public String getNama() {
        return "Express";
    }

    @Override
    public BigDecimal getBiayaTambahan() {
        return BIAYA_TAMBAHAN;
    }

    @Override
    public BigDecimal hitungTotalBiaya(BigDecimal jasa, BigDecimal sparepart) {
        return jasa.add(sparepart).add(BIAYA_TAMBAHAN);
    }
}