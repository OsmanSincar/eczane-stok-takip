package com.eczane.controller;

import com.eczane.model.Tedarikci;
import com.eczane.model.TedarikciGecmisView;
import com.eczane.service.ServiceContext;
import com.eczane.service.TedarikciGecmisService;
import com.eczane.service.TedarikciService;
import com.eczane.util.DialogUtil;
import com.eczane.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Tedarikçi alım geçmişi filtreleme ve görüntüleme controller'ı.
 */
public class TedarikciGecmisController {

    private final TedarikciGecmisService gecmisService = ServiceContext.getDefault().getTedarikciGecmisService();
    private final TedarikciService tedarikciService = ServiceContext.getDefault().getTedarikciService();

    @FXML private ComboBox<Tedarikci> cbTedarikci;
    @FXML private DatePicker dpBaslangic;
    @FXML private DatePicker dpBitis;

    @FXML private TableView<TedarikciGecmisView> tableGecmis;
    @FXML private TableColumn<TedarikciGecmisView, String> colIslemId;
    @FXML private TableColumn<TedarikciGecmisView, String> colTarih;
    @FXML private TableColumn<TedarikciGecmisView, String> colTedarikci;
    @FXML private TableColumn<TedarikciGecmisView, String> colIlacAdi;
    @FXML private TableColumn<TedarikciGecmisView, Integer> colAdet;
    @FXML private TableColumn<TedarikciGecmisView, Double> colAlisFiyati;
    @FXML private TableColumn<TedarikciGecmisView, Double> colToplamTutar;

    @FXML private Label lblToplamIslem;
    @FXML private Label lblToplamHarcama;

    @FXML
    public void initialize() {
        colIslemId.setCellValueFactory(new PropertyValueFactory<>("islemId"));
        colTarih.setCellValueFactory(new PropertyValueFactory<>("tarihFormatted"));
        colTedarikci.setCellValueFactory(new PropertyValueFactory<>("tedarikciAdi"));
        colIlacAdi.setCellValueFactory(new PropertyValueFactory<>("ilacAdi"));
        colAdet.setCellValueFactory(new PropertyValueFactory<>("adet"));
        colAlisFiyati.setCellValueFactory(new PropertyValueFactory<>("alisFiyati"));
        colToplamTutar.setCellValueFactory(new PropertyValueFactory<>("toplamTutar"));

        colAlisFiyati.setCellFactory(ControllerUtil.currencyCellFactory());
        colToplamTutar.setCellFactory(ControllerUtil.currencyCellFactory());

        cbTedarikci.setItems(FXCollections.observableArrayList(tedarikciService.getAll()));
        cbTedarikci.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> filtrele());

        loadGecmis(null, null, null);
    }

    public void initData(String tedarikciId) {
        Tedarikci hedef = tedarikciService.findById(tedarikciId);
        if (hedef != null) {
            cbTedarikci.getSelectionModel().select(hedef);
        }
        loadGecmis(tedarikciId, null, null);
    }

    private void loadGecmis(String tedarikciId, LocalDate baslangic, LocalDate bitis) {
        List<TedarikciGecmisView> list = gecmisService.getGecmisViewList(tedarikciId, baslangic, bitis);
        tableGecmis.setItems(FXCollections.observableArrayList(list));
        lblToplamIslem.setText("Toplam " + list.size() + " işlem");
        lblToplamHarcama.setText("Toplam Alım: " + FormatUtil.formatCurrency(gecmisService.hesaplaToplamHarcama(list)));
    }

    @FXML
    private void filtrele() {
        Tedarikci secili = cbTedarikci.getSelectionModel().getSelectedItem();
        String tedarikciId = secili != null ? secili.getId() : null;

        try {
            loadGecmis(tedarikciId, dpBaslangic.getValue(), dpBitis.getValue());
        } catch (IllegalArgumentException ex) {
            DialogUtil.showWarning("Filtre Hatası", ex.getMessage());
        }
    }

    @FXML
    private void filtreTemizle() {
        cbTedarikci.getSelectionModel().clearSelection();
        dpBaslangic.setValue(null);
        dpBitis.setValue(null);
        loadGecmis(null, null, null);
    }
}
