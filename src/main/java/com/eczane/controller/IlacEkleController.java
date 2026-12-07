package com.eczane.controller;

import com.eczane.model.Ilac;
import com.eczane.model.Stok;
import com.eczane.model.Tedarikci;
import com.eczane.service.IlacService;
import com.eczane.service.ServiceContext;
import com.eczane.service.TedarikciService;
import com.eczane.util.DialogUtil;
import com.eczane.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/**
 * Yeni ilaç ekleme ve mevcut ilaç düzenleme formunu yöneten controller.
 */
public class IlacEkleController {

    private final IlacService ilacService = ServiceContext.getDefault().getIlacService();
    private final TedarikciService tedarikciService = ServiceContext.getDefault().getTedarikciService();

    private Ilac editingIlac;
    private Runnable onCompletedCallback;

    @FXML private Label lblBaslik;
    @FXML private TextField tfIlacAdi;
    @FXML private TextField tfBarkod;
    @FXML private TextField tfEtken;
    @FXML private ComboBox<Tedarikci> cbTedarikci;
    @FXML private Label lblStok;
    @FXML private TextField tfStok;
    @FXML private Label lblKritikSeviye;
    @FXML private TextField tfKritikSeviye;
    @FXML private TextField tfAlis;
    @FXML private TextField tfSatis;
    @FXML private DatePicker dpSkt;

    @FXML private Button btnKaydet;
    @FXML private Button btnTemizle;
    @FXML private Button btnIptal;

    @FXML
    public void initialize() {
        cbTedarikci.setItems(FXCollections.observableArrayList(tedarikciService.getAll()));
        tfKritikSeviye.setText(String.valueOf(Stok.DEFAULT_KRITIK_SEVIYE));
    }

    public void setOnCompletedCallback(Runnable onCompletedCallback) {
        this.onCompletedCallback = onCompletedCallback;
    }

    public void initForEdit(Ilac ilac, Runnable onCompletedCallback) {
        this.editingIlac = ilac;
        this.onCompletedCallback = onCompletedCallback;

        lblBaslik.setText("İlaç Bilgilerini Güncelle (" + ilac.getId() + ")");
        btnKaydet.setText("Güncelle");
        btnTemizle.setVisible(false);
        btnTemizle.setManaged(false);
        btnIptal.setVisible(true);
        btnIptal.setManaged(true);

        lblStok.setVisible(false);
        lblStok.setManaged(false);
        tfStok.setVisible(false);
        tfStok.setManaged(false);

        lblKritikSeviye.setVisible(false);
        lblKritikSeviye.setManaged(false);
        tfKritikSeviye.setVisible(false);
        tfKritikSeviye.setManaged(false);

        tfIlacAdi.setText(ilac.getAd());
        tfBarkod.setText(ilac.getBarkod());
        tfEtken.setText(ilac.getEtkenMadde());
        tfAlis.setText(String.valueOf(ilac.getAlisFiyati()));
        tfSatis.setText(String.valueOf(ilac.getSatisFiyati()));
        dpSkt.setValue(ilac.getSonKullanmaTarihi());

        cbTedarikci.getItems().stream()
                .filter(t -> t.getId().equals(ilac.getTedarikciId()))
                .findFirst()
                .ifPresent(t -> cbTedarikci.getSelectionModel().select(t));
    }

    @FXML
    private void kaydet() {
        try {
            Tedarikci seciliTedarikci = cbTedarikci.getSelectionModel().getSelectedItem();
            if (seciliTedarikci == null) {
                throw new IllegalArgumentException("Lütfen bir tedarikçi seçin.");
            }
            LocalDate skt = dpSkt.getValue();
            double alisFiyati = ValidationUtil.parsePositiveDouble(tfAlis.getText(), "Alış fiyatı");
            double satisFiyati = ValidationUtil.parsePositiveDouble(tfSatis.getText(), "Satış fiyatı");

            if (editingIlac == null) {
                int adet = ValidationUtil.parsePositiveInt(tfStok.getText(), "Başlangıç stok miktarı");
                int kritikSeviye = ValidationUtil.parseNonNegativeInt(tfKritikSeviye.getText(), "Kritik stok seviyesi");

                Ilac yeniIlac = new Ilac(
                        null,
                        tfIlacAdi.getText(),
                        tfBarkod.getText(),
                        tfEtken.getText(),
                        seciliTedarikci.getId(),
                        alisFiyati,
                        satisFiyati,
                        skt
                );
                ilacService.ilacEkle(yeniIlac, adet, kritikSeviye);
                DialogUtil.showInfo("Başarılı", yeniIlac.getAd() + " eklendi, stoklandı ve tedarikçi geçmişine kaydedildi.");
                temizle();
            } else {
                editingIlac.setAd(tfIlacAdi.getText());
                editingIlac.setBarkod(tfBarkod.getText());
                editingIlac.setEtkenMadde(tfEtken.getText());
                editingIlac.setTedarikciId(seciliTedarikci.getId());
                editingIlac.setAlisFiyati(alisFiyati);
                editingIlac.setSatisFiyati(satisFiyati);
                editingIlac.setSonKullanmaTarihi(skt);

                ilacService.ilacGuncelle(editingIlac);
                DialogUtil.showInfo("Başarılı", editingIlac.getAd() + " başarıyla güncellendi.");
                if (onCompletedCallback != null) {
                    onCompletedCallback.run();
                }
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            DialogUtil.showError("Doğrulama Hatası", ex.getMessage());
        } catch (Exception ex) {
            DialogUtil.showError("Hata", "İşlem sırasında beklenmedik bir hata oluştu: " + ex.getMessage());
        }
    }

    @FXML
    private void temizle() {
        tfIlacAdi.clear();
        tfBarkod.clear();
        tfEtken.clear();
        cbTedarikci.getSelectionModel().clearSelection();
        tfStok.clear();
        tfKritikSeviye.setText(String.valueOf(Stok.DEFAULT_KRITIK_SEVIYE));
        tfAlis.clear();
        tfSatis.clear();
        dpSkt.setValue(null);
    }

    @FXML
    private void iptal() {
        if (onCompletedCallback != null) {
            onCompletedCallback.run();
        }
    }
}
