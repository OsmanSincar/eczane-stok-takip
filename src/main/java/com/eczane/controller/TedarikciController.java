package com.eczane.controller;

import com.eczane.model.Tedarikci;
import com.eczane.service.ServiceContext;
import com.eczane.service.TedarikciService;
import com.eczane.util.DialogUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tedarikçi listesi, arama ve CRUD modal pencere yönetimini sağlayan controller.
 */
public class TedarikciController {

    private static final Logger LOGGER = Logger.getLogger(TedarikciController.class.getName());

    private final TedarikciService tedarikciService = ServiceContext.getDefault().getTedarikciService();

    @FXML private TableView<Tedarikci> tedarikciTable;
    @FXML private TableColumn<Tedarikci, String> colID;
    @FXML private TableColumn<Tedarikci, String> colAd;
    @FXML private TableColumn<Tedarikci, String> colYetkili;
    @FXML private TableColumn<Tedarikci, String> colTelefon;
    @FXML private TableColumn<Tedarikci, String> colEmail;
    @FXML private TableColumn<Tedarikci, String> colAdres;

    @FXML private TextField tfFiltre;

    @FXML
    public void initialize() {
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAd.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colYetkili.setCellValueFactory(new PropertyValueFactory<>("yetkili"));
        colTelefon.setCellValueFactory(new PropertyValueFactory<>("telefon"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAdres.setCellValueFactory(new PropertyValueFactory<>("adres"));

        tfFiltre.textProperty().addListener((obs, oldVal, newVal) -> loadTedarikciler(newVal));
        loadTedarikciler();
    }

    public void loadTedarikciler() {
        loadTedarikciler(tfFiltre != null ? tfFiltre.getText() : null);
    }

    public void loadTedarikciler(String filtreMetni) {
        tedarikciTable.setItems(FXCollections.observableArrayList(tedarikciService.ara(filtreMetni)));
    }

    @FXML
    private void filtrele() {
        loadTedarikciler(tfFiltre.getText());
    }

    @FXML
    private void filtreTemizle() {
        tfFiltre.clear();
        loadTedarikciler(null);
    }

    @FXML
    private void handleEkle() {
        openFormWindow(new Tedarikci());
    }

    @FXML
    private void handleGuncelle() {
        Tedarikci secili = tedarikciTable.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen güncellemek istediğiniz tedarikçiyi seçin.");
            return;
        }
        openFormWindow(secili);
    }

    @FXML
    private void handleSil() {
        Tedarikci secili = tedarikciTable.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen silmek istediğiniz tedarikçiyi seçin.");
            return;
        }

        boolean confirmed = DialogUtil.showConfirmation(
                "Tedarikçi Silme Onayı",
                "Tedarikçi Kaydı Silinecek",
                secili.getAd() + " adlı tedarikçiyi silmek istediğinize emin misiniz?"
        );
        if (!confirmed) {
            return;
        }

        try {
            tedarikciService.sil(secili.getId());
            loadTedarikciler();
            DialogUtil.showInfo("Başarılı", "Tedarikçi başarıyla silindi.");
        } catch (IllegalStateException ex) {
            DialogUtil.showWarning("Silme Engellendi", ex.getMessage());
        } catch (Exception ex) {
            DialogUtil.showError("Hata", ex.getMessage());
        }
    }

    @FXML
    private void handleGecmis() {
        Tedarikci secili = tedarikciTable.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen geçmişini görmek istediğiniz tedarikçiyi seçin.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tedarikci_gecmis.fxml"));
            Scene scene = new Scene(loader.load());
            DialogUtil.applyStylesheet(scene);

            Stage stage = new Stage();
            stage.setTitle(secili.getAd() + " - Alım Geçmişi");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);

            TedarikciGecmisController controller = loader.getController();
            controller.initData(secili.getId());

            stage.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Tedarikçi geçmişi penceresi açılamadı.", ex);
            DialogUtil.showError("Hata", "Geçmiş ekranı yüklenirken hata oluştu.");
        }
    }

    private void openFormWindow(Tedarikci tedarikci) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tedarikci_form.fxml"));
            Scene scene = new Scene(loader.load());
            DialogUtil.applyStylesheet(scene);

            Stage stage = new Stage();
            stage.setTitle(tedarikci.getId() == null ? "Yeni Tedarikçi Ekle" : "Tedarikçi Güncelle");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);

            TedarikciFormController controller = loader.getController();
            controller.initData(tedarikci, this);

            stage.showAndWait();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Tedarikçi formu penceresi açılamadı.", ex);
            DialogUtil.showError("Hata", "Form penceresi yüklenirken hata oluştu.");
        }
    }
}
