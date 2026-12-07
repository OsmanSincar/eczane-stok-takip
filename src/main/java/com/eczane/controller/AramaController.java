package com.eczane.controller;

import com.eczane.model.IlacView;
import com.eczane.service.IlacService;
import com.eczane.service.ServiceContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Tüm ilaç, barkod, etken madde ve tedarikçi alanlarında anlık arama yapan controller.
 */
public class AramaController {

    private final IlacService ilacService = ServiceContext.getDefault().getIlacService();

    @FXML private TextField tfArama;
    @FXML private TableView<IlacView> tableSonuc;

    @FXML private TableColumn<IlacView, String> colIlacId;
    @FXML private TableColumn<IlacView, String> colBarkod;
    @FXML private TableColumn<IlacView, String> colIlacAdi;
    @FXML private TableColumn<IlacView, String> colEtken;
    @FXML private TableColumn<IlacView, String> colTedarikci;
    @FXML private TableColumn<IlacView, Integer> colStokMiktar;
    @FXML private TableColumn<IlacView, Double> colAlisFiyati;
    @FXML private TableColumn<IlacView, Double> colSatisFiyati;
    @FXML private TableColumn<IlacView, String> colSkt;

    @FXML
    public void initialize() {
        colIlacId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBarkod.setCellValueFactory(new PropertyValueFactory<>("barkod"));
        colIlacAdi.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colEtken.setCellValueFactory(new PropertyValueFactory<>("etkenMadde"));
        colTedarikci.setCellValueFactory(new PropertyValueFactory<>("tedarikciAdi"));
        colStokMiktar.setCellValueFactory(new PropertyValueFactory<>("stokMiktar"));
        colAlisFiyati.setCellValueFactory(new PropertyValueFactory<>("alisFiyati"));
        colSatisFiyati.setCellValueFactory(new PropertyValueFactory<>("satisFiyati"));
        colSkt.setCellValueFactory(new PropertyValueFactory<>("sktFormatted"));

        colAlisFiyati.setCellFactory(ControllerUtil.currencyCellFactory());
        colSatisFiyati.setCellFactory(ControllerUtil.currencyCellFactory());

        tfArama.textProperty().addListener((obs, oldVal, newVal) -> ara());
        ara();
    }

    @FXML
    public void ara() {
        tableSonuc.setItems(FXCollections.observableArrayList(ilacService.ara(tfArama.getText())));
    }

    @FXML
    private void temizle() {
        tfArama.clear();
        ara();
    }
}
