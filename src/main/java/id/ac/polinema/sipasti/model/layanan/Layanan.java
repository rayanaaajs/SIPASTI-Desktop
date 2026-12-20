package id.ac.polinema.sipasti.model.layanan;

import java.math.BigDecimal;

public interface Layanan {
    String getNama();
    BigDecimal getBiayaTambahan();
    BigDecimal hitungTotalBiaya(BigDecimal jasa, BigDecimal sparepart);
}
