package com.eczane.service;

import com.eczane.model.DashboardSummary;
import com.eczane.model.KullanimLog;
import com.eczane.model.Satis;
import com.eczane.model.StokView;
import com.eczane.repository.LogRepository;
import com.eczane.repository.SatisRepository;
import com.eczane.repository.TedarikciRepository;
import com.eczane.util.DateUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Ana kontrol paneli (Dashboard) KPI ve acil durum verilerini sağlayan servis.
 */
public class DashboardService {

    private final StokService stokService;
    private final SatisRepository satisRepo;
    private final TedarikciRepository tedarikciRepo;
    private final LogRepository logRepo;

    public DashboardService(StokService stokService,
                            SatisRepository satisRepo,
                            TedarikciRepository tedarikciRepo,
                            LogRepository logRepo) {
        this.stokService = stokService;
        this.satisRepo = satisRepo;
        this.tedarikciRepo = tedarikciRepo;
        this.logRepo = logRepo;
    }

    public DashboardSummary getSummary() {
        List<StokView> stokList = stokService.getStokViewList(null, false, false);
        int toplamIlacCesidi = stokList.size();
        int toplamStokAdedi = stokList.stream().mapToInt(StokView::getStokMiktar).sum();
        int kritikStokSayisi = (int) stokList.stream().filter(s -> "Kritik".equals(s.getDurum())).count();
        int tukenenStokSayisi = (int) stokList.stream().filter(s -> "Bitti".equals(s.getDurum())).count();
        int sktYaklasanSayisi = (int) stokList.stream()
                .filter(s -> DateUtil.isExpiringWithinMonths(s.getSkt(), StokService.SKT_UYARI_AY))
                .count();

        LocalDate today = LocalDate.now();
        List<Satis> allSatis = satisRepo.findAll();
        double bugunkuSatis = allSatis.stream()
                .filter(s -> today.equals(s.getTarih()))
                .mapToDouble(Satis::getToplamFiyat)
                .sum();
        double toplamSatis = allSatis.stream()
                .mapToDouble(Satis::getToplamFiyat)
                .sum();

        int toplamTedarikci = tedarikciRepo.count();

        return new DashboardSummary(
                toplamIlacCesidi,
                toplamStokAdedi,
                kritikStokSayisi,
                tukenenStokSayisi,
                sktYaklasanSayisi,
                bugunkuSatis,
                toplamSatis,
                toplamTedarikci
        );
    }

    public List<StokView> getAcilStoklar() {
        return stokService.getStokViewList(null, false, false).stream()
                .filter(s -> "Bitti".equals(s.getDurum())
                        || "Kritik".equals(s.getDurum())
                        || DateUtil.isExpiringWithinMonths(s.getSkt(), StokService.SKT_UYARI_AY))
                .toList();
    }

    public List<KullanimLog> getRecentLogs(int limit) {
        return logRepo.findRecent(limit);
    }
}
