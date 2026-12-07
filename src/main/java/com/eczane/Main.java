package com.eczane;

import com.eczane.database.DataSeeder;
import com.eczane.service.ServiceContext;
import com.eczane.util.DialogUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Eczane Stok Takip Sistemi JavaFX ana uygulama sınıfı.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ServiceContext context = ServiceContext.getDefault();
        DataSeeder.seedIfEmpty(
                context.getTedarikciService(),
                context.getIlacService(),
                context.getSatisService()
        );

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        Scene scene = new Scene(loader.load(), 1180, 740);
        DialogUtil.applyStylesheet(scene);

        stage.setTitle("Eczane Stok Takip Sistemi");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        stage.setResizable(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
