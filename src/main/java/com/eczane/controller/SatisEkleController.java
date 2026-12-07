package com.eczane.controller;

import com.eczane.model.Ilac;
import com.eczane.model.Satis;
import com.eczane.model.StokView;
import com.eczane.service.IlacService;
import com.eczane.service.SatisService;
import com.eczane.service.ServiceContext;
import com.eczane.service.StokService;
import com.eczane.util.DateUtil;
import com.eczane.util.DialogUtil;
import com.eczane.util.FormatUtil;
import com.eczane.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;

/**
 * Satış oluşturma formunu yöneten controller.
 */
public class SatisEkleController {

    private final SatisService satisService = ServiceContext.getDefault().getSatisService();
    private final IlacService ilacService = ServiceContext.getDefault().getIlacService();
    private final StokService stokService = ServiceContext.getDefault().getStokService();

    @FXML private DatePicker dpTarih;
    @FXML private ComboBox<Ilac> cbIlac;
    @FXML private TextField tfBarkod;
    @FXML private Label lblStokBilgi;
    @FXML private TextField tfAdet;
    @FXML private TextField tfBirimFiyat;
    @FXML private TextField tfToplamTutar;

    @FXML private Button btnHesapla;
    @FXML private Button btnKaydet;
    @FXML private Button btnTemizle;

    private boolean syncingSelection;

    @FXML
    public void initialize() {
        dpTarih.setValue(LocalDate.now());
        loadIlaclar();

        cbIlac.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (syncingSelection || newVal == null) {
                return;
            }
            syncingSelection = true;
            try {
                tfBarkod.setText(newVal.getBarkod());
                applySelectedIlac(newVal);
            } finally {
                syncingSelection = false;
            }
        });

        tfBarkod.textProperty().addListener((obs, oldVal, newVal) -> {
            if (syncingSelection) {
                return;
            }
            if (ValidationUtil.isBlank(newVal)) {
                lblStokBilgi.setText("Henüz ilaç seçilmedi");
                return;
            }
            Ilac ilac = ilacService.findByBarkod(newVal.trim());
            syncingSelection = true;
            try {
                if (ilac != null) {
                    cbIlac.getSelectionModel().select(ilac);
                    applySelectedIlac(ilac);
                } else {
                    cbIlac.getSelectionModel().clearSelection();
                    lblStokBilgi.setText("Barkoda ait ilaç bulunamadı");
                    tfBirimFiyat.clear();
                    tfToplamTutar.clear();
                }
            } finally {
                syncingSelection = false;
            }
        });

        tfAdet.textProperty().addListener((obs, oldVal, newVal) -> tryAutoCalculate());
        tfBirimFiyat.textProperty().addListener((obs, oldVal, newVal) -> tryAutoCalculate());
    }

    private void loadIlaclar() {
        List<Ilac> ilaclar = ilacService.getAll();
        cbIlac.setItems(FXCollections.observableArrayList(ilaclar));
    }

    private void applySelectedIlac(Ilac ilac) {
        tfBirimFiyat.setText(String.valueOf(ilac.getSatisFiyati()));

        int mevcutStok = stokService.getStokViewList(ilac.getBarkod(), false, false).stream()
                .filter(s -> s.getIlacId().equals(ilac.getId()))
                .mapToInt(StokView::getStokMiktar)
                .findFirst()
                .orElse(0);

        String sktStr = DateUtil.formatDisplay(ilac.getSonKullanmaTarihi());
        String uyari = DateUtil.isExpired(ilac.getSonKullanmaTarihi()) ? " [SKT GEÇMİŞ!]" : "";
        lblStokBilgi.setText("Mevcut Stok: " + mevcutStok + " kutu  |  SKT: " + sktStr + uyari);
        tryAutoCalculate();
    }

    private void tryAutoCalculate() {
        if (ValidationUtil.isBlank(tfAdet.getText()) || ValidationUtil.isBlank(tfBirimFiyat.getText())) {
            tfToplamTutar.clear();
            return;
        }
        try {
            int adet = ValidationUtil.parsePositiveInt(tfAdet.getText(), "Adet");
            double birimFiyat = ValidationUtil.parsePositiveDouble(tfBirimFiyat.getText(), "Birim fiyat");
            tfToplamTutar.setText(FormatUtil.formatNumber(adet * birimFiyat));
        } catch (IllegalArgumentException ignored) {
            tfToplamTutar.clear();
        }
    }

    @FXML
    private void hesapla() {
        try {
            int adet = ValidationUtil.parsePositiveInt(tfAdet.getText(), "Adet");
            double birimFiyat = ValidationUtil.parsePositiveDouble(tfBirimFiyat.getText(), "Birim fiyat");
            tfToplamTutar.setText(FormatUtil.formatNumber(adet * birimFiyat));
        } catch (IllegalArgumentException ex) {
            DialogUtil.showError("Hesaplama Hatası", ex.getMessage());
        }
    }

    @FXML
    private void satisKaydet() {
        try {
            String barkod = tfBarkod.getText();
            int adet = ValidationUtil.parsePositiveInt(tfAdet.getText(), "Adet");
            double birimFiyat = ValidationUtil.parsePositiveDouble(tfBirimFiyat.getText(), "Birim fiyat");
            LocalDate tarih = dpTarih.getValue() != null ? dpTarih.getValue() : LocalDate.now();

            Satis satis = satisService.satisYap(barkod, adet, birimFiyat, tarih);
            DialogUtil.showInfo(
                    "Satış Tamamlandı",
                    satis.getIlacAdiSnapshot() + " x" + satis.getAdet() + " satışı kaydedildi.\n"
                            + "Toplam Tutar: " + FormatUtil.formatCurrency(satis.getToplamFiyat())
            );
            temizle();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            DialogUtil.showError("Satış Hatası", ex.getMessage());
        } catch (Exception ex) {
            DialogUtil.showError("Hata", "Satış sırasında beklenmedik bir hata oluştu: " + ex.getMessage());
        }
    }

    @FXML
    private void temizle() {
        syncingSelection = true;
        try {
            cbIlac.getSelectionModel().clearSelection();
            tfBarkod.clear();
            tfAdet.clear();
            tfBirimFiyat.clear();
            tfToplamTutar.clear();
            lblStokBilgi.setText("Henüz ilaç seçilmedi");
            dpTarih.setValue(LocalDate.now());
        } finally {
            syncingSelection = false;
        }
    }
}
