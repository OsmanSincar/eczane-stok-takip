package com.eczane.model;

import com.eczane.util.DateUtil;

import java.time.LocalDate;

/**
 * Tedarikçi alım geçmişi tablosu için görünüm modeli.
 */
public class TedarikciGecmisView {

    private final String islemId;
    private final LocalDate tarih;
    private final String tedarikciAdi;
    private final String ilacAdi;
    private final int adet;
    private final double alisFiyati;
    private final double toplamTutar;

    public TedarikciGecmisView(String islemId,
                               LocalDate tarih,
                               String tedarikciAdi,
                               String ilacAdi,
                               int adet,
                               double alisFiyati,
                               double toplamTutar) {
        this.islemId = islemId;
        this.tarih = tarih;
        this.tedarikciAdi = tedarikciAdi;
        this.ilacAdi = ilacAdi;
        this.adet = adet;
        this.alisFiyati = alisFiyati;
        this.toplamTutar = toplamTutar;
    }

    public String getIslemId() {
        return islemId;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public String getTarihFormatted() {
        return DateUtil.formatDisplay(tarih);
    }

    public String getTedarikciAdi() {
        return tedarikciAdi;
    }

    public String getIlacAdi() {
        return ilacAdi;
    }

    public int getAdet() {
        return adet;
    }

    public double getAlisFiyati() {
        return alisFiyati;
    }

    public double getToplamTutar() {
        return toplamTutar;
    }
}
