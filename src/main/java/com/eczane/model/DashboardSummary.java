package com.eczane.model;

/**
 * Ana kontrol paneli (Dashboard) özet KPI metrikleri.
 */
public record DashboardSummary(
        int toplamIlacCesidi,
        int toplamStokAdedi,
        int kritikStokSayisi,
        int tukenenStokSayisi,
        int sktYaklasanSayisi,
        double bugunkuSatisTutari,
        double toplamSatisTutari,
        int toplamTedarikciSayisi
) {
}
