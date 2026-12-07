package com.eczane.controller;

import com.eczane.model.Ilac;
import com.eczane.model.IlacView;
import com.eczane.service.IlacService;
import com.eczane.service.ServiceContext;
import com.eczane.util.DialogUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * İlaç listeleme, arama, düzenleme ve silme işlemlerini yöneten controller.
 */
public class IlaclarController {

    private final IlacService ilacService = ServiceContext.getDefault().getIlacService();
    private MainController mainController;

    @FXML private TextField tfArama;
    @FXML private TableView<IlacView> tableIlac;
    @FXML private TableColumn<IlacView, String> colId;
    @FXML private TableColumn<IlacView, String> colBarkod;
    @FXML private TableColumn<IlacView, String> colAd;
    @FXML private TableColumn<IlacView, String> colEtken;
    @FXML private TableColumn<IlacView, String> colTedarikci;
    @FXML private TableColumn<IlacView, Integer> colStok;
    @FXML private TableColumn<IlacView, Double> colAlisFiyati;
    @FXML private TableColumn<IlacView, Double> colSatisFiyati;
    @FXML private TableColumn<IlacView, String> colSkt;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBarkod.setCellValueFactory(new PropertyValueFactory<>("barkod"));
        colAd.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colEtken.setCellValueFactory(new PropertyValueFactory<>("etkenMadde"));
        colTedarikci.setCellValueFactory(new PropertyValueFactory<>("tedarikciAdi"));
        colStok.setCellValueFactory(new PropertyValueFactory<>("stokMiktar"));
        colAlisFiyati.setCellValueFactory(new PropertyValueFactory<>("alisFiyati"));
        colSatisFiyati.setCellValueFactory(new PropertyValueFactory<>("satisFiyati"));
        colSkt.setCellValueFactory(new PropertyValueFactory<>("sktFormatted"));

        colAlisFiyati.setCellFactory(ControllerUtil.currencyCellFactory());
        colSatisFiyati.setCellFactory(ControllerUtil.currencyCellFactory());

        tfArama.textProperty().addListener((obs, oldVal, newVal) -> loadIlaclar(newVal));
        loadIlaclar(null);
    }

    private void loadIlaclar(String query) {
        tableIlac.setItems(FXCollections.observableArrayList(ilacService.ara(query)));
    }

    @FXML
    private void handleAra() {
        loadIlaclar(tfArama.getText());
    }

    @FXML
    private void handleTemizle() {
        tfArama.clear();
        loadIlaclar(null);
    }

    @FXML
    private void handleYeniIlac() {
        if (mainController != null) {
            mainController.openIlacEkle();
        }
    }

    @FXML
    private void handleDuzenle() {
        IlacView secili = tableIlac.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen düzenlemek istediğiniz ilacı listeden seçin.");
            return;
        }
        Ilac ilac = ilacService.findById(secili.getId());
        if (ilac != null && mainController != null) {
            mainController.openIlacDuzenle(ilac);
        }
    }

    @FXML
    private void handleSil() {
        IlacView secili = tableIlac.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen silmek istediğiniz ilacı listeden seçin.");
            return;
        }

        boolean confirmed = DialogUtil.showConfirmation(
                "Silme Onayı",
                "İlaç Kaydı Silinecek",
                secili.getAd() + " adlı ilacı silmek istediğinize emin misiniz?\n(Geçmiş satış kayıtları korunacaktır.)"
        );
        if (!confirmed) {
            return;
        }

        try {
            ilacService.ilacSil(secili.getId());
            loadIlaclar(tfArama.getText());
            DialogUtil.showInfo("Başarılı", "İlaç başarıyla silindi.");
        } catch (Exception ex) {
            DialogUtil.showError("Hata", ex.getMessage());
        }
    }
}
