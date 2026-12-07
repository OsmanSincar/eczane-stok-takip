package com.eczane.service;

import com.eczane.model.Tedarikci;
import com.eczane.model.TedarikciGecmisView;
import com.eczane.repository.TedarikciGecmisRepository;
import com.eczane.repository.TedarikciRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tedarikçi alım geçmişi sorgulama ve özet hesaplama servisi.
 */
public class TedarikciGecmisService {

    private final TedarikciGecmisRepository gecmisRepo;
    private final TedarikciRepository tedarikciRepo;

    public TedarikciGecmisService(TedarikciGecmisRepository gecmisRepo,
                                  TedarikciRepository tedarikciRepo) {
        this.gecmisRepo = gecmisRepo;
        this.tedarikciRepo = tedarikciRepo;
    }

    public List<TedarikciGecmisView> getGecmisViewList(String tedarikciId, LocalDate baslangic, LocalDate bitis) {
        if (baslangic != null && bitis != null && baslangic.isAfter(bitis)) {
            throw new IllegalArgumentException("Başlangıç tarihi, bitiş tarihinden sonra olamaz.");
        }

        Map<String, String> tedarikciMap = tedarikciRepo.findAll().stream()
                .collect(Collectors.toMap(Tedarikci::getId, Tedarikci::getAd));

        return gecmisRepo.findFiltered(tedarikciId, baslangic, bitis).stream()
                .map(g -> new TedarikciGecmisView(
                        g.getId(),
                        g.getTarih(),
                        tedarikciMap.getOrDefault(g.getTedarikciId(), "Bilinmiyor"),
                        g.getIlacAdiSnapshot(),
                        g.getAdet(),
                        g.getAlisFiyati(),
                        g.getToplam()
                ))
                .toList();
    }

    public double hesaplaToplamHarcama(List<TedarikciGecmisView> list) {
        if (list == null) {
            return 0.0;
        }
        return list.stream().mapToDouble(TedarikciGecmisView::getToplamTutar).sum();
    }
}
