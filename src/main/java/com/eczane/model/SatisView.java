package com.eczane.model;

import com.eczane.util.DateUtil;

import java.time.LocalDate;

/**
 * Satış listesi ekranı için görünüm modeli.
 */
public class SatisView {

    private final String satisId;
    private final LocalDate tarih;
    private final String ilacAdi;
    private final int adet;
    private final double birimFiyat;
    private final double toplamTutar;

    public SatisView(String satisId,
                     LocalDate tarih,
                     String ilacAdi,
                     int adet,
                     double birimFiyat,
                     double toplamTutar) {
        this.satisId = satisId;
        this.tarih = tarih;
        this.ilacAdi = ilacAdi;
        this.adet = adet;
        this.birimFiyat = birimFiyat;
        this.toplamTutar = toplamTutar;
    }

    public String getSatisId() {
        return satisId;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public String getTarihFormatted() {
        return DateUtil.formatDisplay(tarih);
    }

    public String getIlacAdi() {
        return ilacAdi;
    }

    public int getAdet() {
        return adet;
    }

    public double getBirimFiyat() {
        return birimFiyat;
    }

    public double getToplamTutar() {
        return toplamTutar;
    }
}
