package com.eczane.controller;

import com.eczane.model.SatisView;
import com.eczane.service.SatisService;
import com.eczane.service.ServiceContext;
import com.eczane.util.DialogUtil;
import com.eczane.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Satış geçmişi listeleme ve tarih aralığı filtreleme controller'ı.
 */
public class SatisController {

    private final SatisService satisService = ServiceContext.getDefault().getSatisService();

    @FXML private DatePicker dpBaslangic;
    @FXML private DatePicker dpBitis;

    @FXML private TableView<SatisView> tableSatis;
    @FXML private TableColumn<SatisView, String> colSatisId;
    @FXML private TableColumn<SatisView, String> colTarih;
    @FXML private TableColumn<SatisView, String> colIlacAdi;
    @FXML private TableColumn<SatisView, Integer> colAdet;
    @FXML private TableColumn<SatisView, Double> colBirimFiyat;
    @FXML private TableColumn<SatisView, Double> colToplamTutar;

    @FXML private Label lblKayitSayisi;
    @FXML private Label lblToplamCiro;

    @FXML
    public void initialize() {
        colSatisId.setCellValueFactory(new PropertyValueFactory<>("satisId"));
        colTarih.setCellValueFactory(new PropertyValueFactory<>("tarihFormatted"));
        colIlacAdi.setCellValueFactory(new PropertyValueFactory<>("ilacAdi"));
        colAdet.setCellValueFactory(new PropertyValueFactory<>("adet"));
        colBirimFiyat.setCellValueFactory(new PropertyValueFactory<>("birimFiyat"));
        colToplamTutar.setCellValueFactory(new PropertyValueFactory<>("toplamTutar"));

        colBirimFiyat.setCellFactory(ControllerUtil.currencyCellFactory());
        colToplamTutar.setCellFactory(ControllerUtil.currencyCellFactory());

        loadSatislar(null, null);
    }

    private void loadSatislar(LocalDate baslangic, LocalDate bitis) {
        List<SatisView> list = satisService.getSatisViewList(baslangic, bitis);
        tableSatis.setItems(FXCollections.observableArrayList(list));
        lblKayitSayisi.setText("Toplam " + list.size() + " satış");
        lblToplamCiro.setText("Toplam Ciro: " + FormatUtil.formatCurrency(satisService.hesaplaToplamCiro(list)));
    }

    @FXML
    private void filtrele() {
        try {
            loadSatislar(dpBaslangic.getValue(), dpBitis.getValue());
        } catch (IllegalArgumentException ex) {
            DialogUtil.showWarning("Filtre Hatası", ex.getMessage());
        }
    }

    @FXML
    private void filtreTemizle() {
        dpBaslangic.setValue(null);
        dpBitis.setValue(null);
        loadSatislar(null, null);
    }
}
