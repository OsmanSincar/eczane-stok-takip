package com.eczane.model;

import com.eczane.util.DateUtil;

import java.time.LocalDate;

/**
 * Stok durumu ekranı için İlaç, Stok ve Tedarikçi bilgilerini birleştiren görünüm modeli.
 */
public class StokView {

    private final String ilacId;
    private final String ad;
    private final String barkod;
    private final String etkenMadde;
    private final String tedarikciAdi;
    private final int stokMiktar;
    private final int kritikSeviye;
    private final LocalDate skt;
    private final String durum;

    public StokView(String ilacId,
                    String ad,
                    String barkod,
                    String etkenMadde,
                    String tedarikciAdi,
                    int stokMiktar,
                    int kritikSeviye,
                    LocalDate skt,
                    String durum) {
        this.ilacId = ilacId;
        this.ad = ad;
        this.barkod = barkod;
        this.etkenMadde = etkenMadde;
        this.tedarikciAdi = tedarikciAdi;
        this.stokMiktar = stokMiktar;
        this.kritikSeviye = kritikSeviye;
        this.skt = skt;
        this.durum = durum;
    }

    public String getIlacId() {
        return ilacId;
    }

    public String getAd() {
        return ad;
    }

    public String getBarkod() {
        return barkod;
    }

    public String getEtkenMadde() {
        return etkenMadde;
    }

    public String getTedarikciAdi() {
        return tedarikciAdi;
    }

    public int getStokMiktar() {
        return stokMiktar;
    }

    public int getKritikSeviye() {
        return kritikSeviye;
    }

    public LocalDate getSkt() {
        return skt;
    }

    public String getSktFormatted() {
        return DateUtil.formatDisplay(skt);
    }

    public String getDurum() {
        return durum;
    }
}
