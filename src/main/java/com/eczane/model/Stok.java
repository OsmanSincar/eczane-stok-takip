package com.eczane.model;

/**
 * İlaç stok miktarı ve kritik seviye modeli.
 */
public class Stok {

    public static final int DEFAULT_KRITIK_SEVIYE = 10;

    private String ilacId;
    private int miktar;
    private int kritikSeviye;

    public Stok() {
        this.kritikSeviye = DEFAULT_KRITIK_SEVIYE;
    }

    public Stok(String ilacId, int miktar) {
        this(ilacId, miktar, DEFAULT_KRITIK_SEVIYE);
    }

    public Stok(String ilacId, int miktar, int kritikSeviye) {
        this.ilacId = ilacId;
        this.miktar = miktar;
        this.kritikSeviye = kritikSeviye;
    }

    public String getIlacId() {
        return ilacId;
    }

    public void setIlacId(String ilacId) {
        this.ilacId = ilacId;
    }

    public int getMiktar() {
        return miktar;
    }

    public void setMiktar(int miktar) {
        this.miktar = miktar;
    }

    public int getKritikSeviye() {
        return kritikSeviye;
    }

    public void setKritikSeviye(int kritikSeviye) {
        this.kritikSeviye = kritikSeviye;
    }
}
