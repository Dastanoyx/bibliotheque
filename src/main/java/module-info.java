module org.poo2.bibliotheque {
    requires javafx.controls;   // TableView, Button, TextField...
    requires javafx.fxml;       // chargement des fichiers .fxml
    requires java.sql;          // JDBC : Connection, PreparedStatement...

    // FXMLLoader crée le contrôleur et remplit les champs @FXML par réflexion
    opens org.poo2.bibliotheque.controller to javafx.fxml;

    exports org.poo2.bibliotheque;
}
