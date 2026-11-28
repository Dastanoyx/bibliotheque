package org.poo2.bibliotheque;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Point d'entrée de l'application (renommé à partir du HelloApplication généré par IntelliJ).
 */
public class BibliothequeApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(BibliothequeApplication.class.getResource("livre-view.fxml"));
        Scene scene = new Scene(loader.load(), 1120, 660);
        scene.getStylesheets().add(
                BibliothequeApplication.class.getResource("styles.css").toExternalForm());

        stage.setTitle("Bibliothèque · Gestion des livres");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
