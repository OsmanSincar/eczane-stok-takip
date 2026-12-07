package com.eczane.controller;

import com.eczane.model.Ilac;
import com.eczane.model.StokView;
import com.eczane.service.IlacService;
import com.eczane.service.ServiceContext;
import com.eczane.service.StokService;
import com.eczane.util.DialogUtil;
import com.eczane.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Stok durumu takibi, kritik/SKT filtreleme ve stok giriş işlemlerini yöneten controller.
 */
public class StokController {

    private final StokService stokService = ServiceContext.getDefault().getStokService();
    private final IlacService ilacService = ServiceContext.getDefault().getIlacService();

    @FXML private TextField tfFiltre;
    @FXML private TableView<StokView> tableStok;

    @FXML private TableColumn<StokView, String> colId;
    @FXML private TableColumn<StokView, String> colBarkod;
    @FXML private TableColumn<StokView, String> colAd;
    @FXML private TableColumn<StokView, String> colEtken;
    @FXML private TableColumn<StokView, String> colTedarikci;
    @FXML private TableColumn<StokView, Integer> colStokMiktar;
    @FXML private TableColumn<StokView, Integer> colKritikSeviye;
    @FXML private TableColumn<StokView, String> colSkt;
    @FXML private TableColumn<StokView, String> colDurum;

    private boolean sadeceKritikMode;
    private boolean sktYaklasanMode;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("ilacId"));
        colBarkod.setCellValueFactory(new PropertyValueFactory<>("barkod"));
        colAd.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colEtken.setCellValueFactory(new PropertyValueFactory<>("etkenMadde"));
        colTedarikci.setCellValueFactory(new PropertyValueFactory<>("tedarikciAdi"));
        colStokMiktar.setCellValueFactory(new PropertyValueFactory<>("stokMiktar"));
        colKritikSeviye.setCellValueFactory(new PropertyValueFactory<>("kritikSeviye"));
        colSkt.setCellValueFactory(new PropertyValueFactory<>("sktFormatted"));
        colDurum.setCellValueFactory(new PropertyValueFactory<>("durum"));
        colDurum.setCellFactory(ControllerUtil.stockStatusCellFactory());

        tfFiltre.textProperty().addListener((obs, oldVal, newVal) -> refreshTable());
        refreshTable();
    }

    private void refreshTable() {
        tableStok.setItems(FXCollections.observableArrayList(
                stokService.getStokViewList(tfFiltre.getText(), sadeceKritikMode, sktYaklasanMode)
        ));
    }

    @FXML
    private void tumStokGoster() {
        sadeceKritikMode = false;
        sktYaklasanMode = false;
        tfFiltre.clear();
        refreshTable();
    }

    @FXML
    private void kritikStokGoster() {
        sadeceKritikMode = true;
        sktYaklasanMode = false;
        refreshTable();
    }

    @FXML
    private void sktYaklasanlar() {
        sadeceKritikMode = false;
        sktYaklasanMode = true;
        refreshTable();
    }

    @FXML
    private void filtrele() {
        refreshTable();
    }

    @FXML
    private void stokEkle() {
        StokView secili = tableStok.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen stok eklemek istediğiniz ilacı tablodan seçin.");
            return;
        }

        Ilac ilac = ilacService.findById(secili.getIlacId());
        double varsayilanAlis = ilac != null ? ilac.getAlisFiyati() : 0.0;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Stok Girişi");
        dialog.setHeaderText(secili.getAd() + " (Mevcut Stok: " + secili.getStokMiktar() + ")");
        DialogUtil.applyStylesheet(dialog.getDialogPane().getScene());

        ButtonType btnOnayla = new ButtonType("Stok Ekle", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOnayla, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField tfMiktar = new TextField();
        tfMiktar.setPromptText("Örn: 25");
        TextField tfAlisFiyati = new TextField(String.valueOf(varsayilanAlis));

        grid.add(new Label("Eklenecek Adet:"), 0, 0);
        grid.add(tfMiktar, 1, 0);
        grid.add(new Label("Birim Alış Fiyatı (₺):"), 0, 1);
        grid.add(tfAlisFiyati, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnOnayla) {
            try {
                int eklenecekAdet = ValidationUtil.parsePositiveInt(tfMiktar.getText(), "Eklenecek adet");
                double birimAlis = ValidationUtil.parsePositiveDouble(tfAlisFiyati.getText(), "Birim alış fiyatı");

                stokService.stokEkle(secili.getIlacId(), eklenecekAdet, birimAlis);
                refreshTable();
                DialogUtil.showInfo("Başarılı", secili.getAd() + " stoğuna +" + eklenecekAdet + " adet eklendi.");
            } catch (Exception ex) {
                DialogUtil.showError("Hata", ex.getMessage());
            }
        }
    }

    @FXML
    private void kritikSeviyeAyarla() {
        StokView secili = tableStok.getSelectionModel().getSelectedItem();
        if (secili == null) {
            DialogUtil.showWarning("Seçim Yapılmadı", "Lütfen kritik seviyesini değiştirmek istediğiniz ilacı seçin.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(secili.getKritikSeviye()));
        dialog.setTitle("Kritik Seviye Ayarla");
        dialog.setHeaderText(secili.getAd());
        dialog.setContentText("Yeni kritik stok seviyesi:");
        DialogUtil.applyStylesheet(dialog.getDialogPane().getScene());

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(value -> {
            try {
                int yeniSeviye = ValidationUtil.parseNonNegativeInt(value, "Kritik seviye");
                stokService.kritikSeviyeGuncelle(secili.getIlacId(), yeniSeviye);
                refreshTable();
                DialogUtil.showInfo("Başarılı", "Kritik seviye güncellendi.");
            } catch (Exception ex) {
                DialogUtil.showError("Hata", ex.getMessage());
            }
        });
    }
}
