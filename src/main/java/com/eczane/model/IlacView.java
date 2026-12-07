package com.eczane.model;

import com.eczane.util.DateUtil;

import java.time.LocalDate;

/**
 * İlaç listesi ve gelişmiş arama tabloları için birleştirilmiş görünüm modeli.
 */
public class IlacView {

    private final String id;
    private final String ad;
    private final String barkod;
    private final String etkenMadde;
    private final String tedarikciId;
    private final String tedarikciAdi;
    private final double alisFiyati;
    private final double satisFiyati;
    private final LocalDate sonKullanmaTarihi;
    private final int stokMiktar;

    public IlacView(String id,
                    String ad,
                    String barkod,
                    String etkenMadde,
                    String tedarikciId,
                    String tedarikciAdi,
                    double alisFiyati,
                    double satisFiyati,
                    LocalDate sonKullanmaTarihi,
                    int stokMiktar) {
        this.id = id;
        this.ad = ad;
        this.barkod = barkod;
        this.etkenMadde = etkenMadde;
        this.tedarikciId = tedarikciId;
        this.tedarikciAdi = tedarikciAdi;
        this.alisFiyati = alisFiyati;
        this.satisFiyati = satisFiyati;
        this.sonKullanmaTarihi = sonKullanmaTarihi;
        this.stokMiktar = stokMiktar;
    }

    public String getId() {
        return id;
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

    public String getTedarikciId() {
        return tedarikciId;
    }

    public String getTedarikciAdi() {
        return tedarikciAdi;
    }

    public double getAlisFiyati() {
        return alisFiyati;
    }

    public double getSatisFiyati() {
        return satisFiyati;
    }

    public LocalDate getSonKullanmaTarihi() {
        return sonKullanmaTarihi;
    }

    public String getSktFormatted() {
        return DateUtil.formatDisplay(sonKullanmaTarihi);
    }

    public int getStokMiktar() {
        return stokMiktar;
    }
}
