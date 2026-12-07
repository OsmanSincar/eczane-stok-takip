package com.eczane.controller;

import com.eczane.model.DashboardSummary;
import com.eczane.model.KullanimLog;
import com.eczane.model.StokView;
import com.eczane.service.DashboardService;
import com.eczane.service.ServiceContext;
import com.eczane.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Kontrol paneli (Dashboard) KPI kartlarını, acil stok uyarılarını ve son etkinlikleri gösterir.
 */
public class DashboardController {

    private final DashboardService dashboardService = ServiceContext.getDefault().getDashboardService();
    private MainController mainController;

    @FXML private Label lblToplamIlac;
    @FXML private Label lblToplamStok;
    @FXML private Label lblKritikSayisi;
    @FXML private Label lblTukenenSayisi;
    @FXML private Label lblSktYaklasan;
    @FXML private Label lblTedarikciSayisi;
    @FXML private Label lblBugunkuCiro;
    @FXML private Label lblToplamCiro;

    @FXML private TableView<StokView> tableAcil;
    @FXML private TableColumn<StokView, String> colAcilAd;
    @FXML private TableColumn<StokView, Integer> colAcilMiktar;
    @FXML private TableColumn<StokView, String> colAcilSkt;
    @FXML private TableColumn<StokView, String> colAcilDurum;

    @FXML private ListView<String> listLoglar;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        colAcilAd.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colAcilMiktar.setCellValueFactory(new PropertyValueFactory<>("stokMiktar"));
        colAcilSkt.setCellValueFactory(new PropertyValueFactory<>("sktFormatted"));
        colAcilDurum.setCellValueFactory(new PropertyValueFactory<>("durum"));
        colAcilDurum.setCellFactory(ControllerUtil.stockStatusCellFactory());

        refreshDashboard();
    }

    public void refreshDashboard() {
        DashboardSummary summary = dashboardService.getSummary();

        lblToplamIlac.setText(String.valueOf(summary.toplamIlacCesidi()));
        lblToplamStok.setText("Toplam " + summary.toplamStokAdedi() + " kutu stok");

        int acilStokSayisi = summary.kritikStokSayisi() + summary.tukenenStokSayisi();
        lblKritikSayisi.setText(String.valueOf(acilStokSayisi));
        lblTukenenSayisi.setText(summary.tukenenStokSayisi() + " ilaç tamamen tükendi");

        lblSktYaklasan.setText(String.valueOf(summary.sktYaklasanSayisi()));
        lblTedarikciSayisi.setText(summary.toplamTedarikciSayisi() + " kayıtlı tedarikçi");

        lblBugunkuCiro.setText(FormatUtil.formatCurrency(summary.bugunkuSatisTutari()));
        lblToplamCiro.setText("Genel toplam: " + FormatUtil.formatCurrency(summary.toplamSatisTutari()));

        tableAcil.setItems(FXCollections.observableArrayList(dashboardService.getAcilStoklar()));

        List<String> logItems = dashboardService.getRecentLogs(15).stream()
                .map(KullanimLog::toString)
                .toList();
        listLoglar.setItems(FXCollections.observableArrayList(logItems));
    }

    @FXML
    private void goSatisYap() {
        if (mainController != null) {
            mainController.openSatisEkle();
        }
    }

    @FXML
    private void goIlacEkle() {
        if (mainController != null) {
            mainController.openIlacEkle();
        }
    }

    @FXML
    private void goStok() {
        if (mainController != null) {
            mainController.openStok();
        }
    }
}
