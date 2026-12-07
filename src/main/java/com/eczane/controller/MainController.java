package com.eczane.controller;

import com.eczane.model.Ilac;
import com.eczane.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ana pencere kenar çubuğu navigasyonunu ve içerik alanı geçişlerini yönetir.
 */
public class MainController {

    private static final Logger LOGGER = Logger.getLogger(MainController.class.getName());

    @FXML private StackPane contentArea;

    @FXML private Button btnDashboard;
    @FXML private Button btnArama;
    @FXML private Button btnIlaclar;
    @FXML private Button btnIlacEkle;
    @FXML private Button btnStok;
    @FXML private Button btnSatisEkle;
    @FXML private Button btnSatis;
    @FXML private Button btnTedarikci;
    @FXML private Button btnTedarikciGecmis;

    private List<Button> navButtons;

    @FXML
    public void initialize() {
        navButtons = List.of(
                btnDashboard, btnArama, btnIlaclar, btnIlacEkle,
                btnStok, btnSatisEkle, btnSatis, btnTedarikci, btnTedarikciGecmis
        );
        openDashboard();
    }

    @FXML
    public void openDashboard() {
        DashboardController controller = loadView("/fxml/dashboard.fxml", btnDashboard);
        if (controller != null) {
            controller.setMainController(this);
        }
    }

    @FXML
    public void openArama() {
        loadView("/fxml/arama.fxml", btnArama);
    }

    @FXML
    public void openIlaclar() {
        IlaclarController controller = loadView("/fxml/ilaclar.fxml", btnIlaclar);
        if (controller != null) {
            controller.setMainController(this);
        }
    }

    @FXML
    public void openIlacEkle() {
        IlacEkleController controller = loadView("/fxml/ilac_ekle.fxml", btnIlacEkle);
        if (controller != null) {
            controller.setOnCompletedCallback(this::openIlaclar);
        }
    }

    public void openIlacDuzenle(Ilac ilac) {
        IlacEkleController controller = loadView("/fxml/ilac_ekle.fxml", btnIlaclar);
        if (controller != null) {
            controller.initForEdit(ilac, this::openIlaclar);
        }
    }

    @FXML
    public void openStok() {
        loadView("/fxml/stok.fxml", btnStok);
    }

    @FXML
    public void openSatisEkle() {
        loadView("/fxml/satis_ekle.fxml", btnSatisEkle);
    }

    @FXML
    public void openSatis() {
        loadView("/fxml/satis.fxml", btnSatis);
    }

    @FXML
    public void openTedarikci() {
        loadView("/fxml/tedarikci.fxml", btnTedarikci);
    }

    @FXML
    public void openTedarikciGecmis() {
        loadView("/fxml/tedarikci_gecmis.fxml", btnTedarikciGecmis);
    }

    private <T> T loadView(String fxmlPath, Button activeButton) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
            setActiveNavButton(activeButton);
            return loader.getController();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Görünüm yüklenirken hata oluştu: " + fxmlPath, ex);
            DialogUtil.showError("Görünüm Hatası", "Ekran yüklenemedi: " + fxmlPath);
            return null;
        }
    }

    private void setActiveNavButton(Button activeButton) {
        if (navButtons == null) {
            return;
        }
        for (Button btn : navButtons) {
            if (btn != null) {
                btn.getStyleClass().remove("nav-button-active");
            }
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-button-active")) {
            activeButton.getStyleClass().add("nav-button-active");
        }
    }
}
