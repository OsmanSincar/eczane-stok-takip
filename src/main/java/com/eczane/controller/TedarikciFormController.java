package com.eczane.controller;

import com.eczane.model.Tedarikci;
import com.eczane.service.ServiceContext;
import com.eczane.service.TedarikciService;
import com.eczane.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Tedarikçi ekleme ve güncelleme modal form controller'ı.
 */
public class TedarikciFormController {

    private final TedarikciService tedarikciService = ServiceContext.getDefault().getTedarikciService();

    private Tedarikci currentTedarikci;
    private TedarikciController parentController;

    @FXML private TextField txtID;
    @FXML private TextField txtAd;
    @FXML private TextField txtTelefon;
    @FXML private TextField txtEmail;
    @FXML private TextField txtYetkili;
    @FXML private TextArea txtAdres;
    @FXML private Label lblHataMesaj;
    @FXML private Button btnIptal;

    @FXML
    public void initialize() {
        if (lblHataMesaj != null) {
            lblHataMesaj.setText("");
        }
    }

    public void initData(Tedarikci tedarikci, TedarikciController parent) {
        this.currentTedarikci = tedarikci;
        this.parentController = parent;

        if (tedarikci.getId() != null && !tedarikci.getId().isBlank()) {
            txtID.setText(tedarikci.getId());
            txtAd.setText(tedarikci.getAd());
            txtTelefon.setText(tedarikci.getTelefon());
            txtAdres.setText(tedarikci.getAdres());
            txtEmail.setText(tedarikci.getEmail());
            txtYetkili.setText(tedarikci.getYetkili());
        } else {
            txtID.setText("Yeni Kayıt (Otomatik ID)");
        }
        txtID.setDisable(true);
    }

    @FXML
    private void handleKaydet() {
        lblHataMesaj.setText("");

        currentTedarikci.setAd(txtAd.getText());
        currentTedarikci.setTelefon(txtTelefon.getText());
        currentTedarikci.setEmail(txtEmail.getText());
        currentTedarikci.setYetkili(txtYetkili.getText());
        currentTedarikci.setAdres(txtAdres.getText());

        try {
            boolean isNew = currentTedarikci.getId() == null || currentTedarikci.getId().isBlank();
            if (isNew) {
                tedarikciService.ekle(currentTedarikci);
                DialogUtil.showInfo("Başarılı", currentTedarikci.getAd() + " sisteme eklendi.");
            } else {
                tedarikciService.guncelle(currentTedarikci);
                DialogUtil.showInfo("Başarılı", currentTedarikci.getAd() + " güncellendi.");
            }
            if (parentController != null) {
                parentController.loadTedarikciler();
            }
            closeStage();
        } catch (IllegalArgumentException ex) {
            lblHataMesaj.setText(ex.getMessage());
        } catch (Exception ex) {
            DialogUtil.showError("Hata", "Tedarikçi kaydedilemedi: " + ex.getMessage());
        }
    }

    @FXML
    private void handleIptal() {
        closeStage();
    }

    private void closeStage() {
        Stage stage = (Stage) btnIptal.getScene().getWindow();
        stage.close();
    }
}
