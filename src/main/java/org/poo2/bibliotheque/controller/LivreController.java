package org.poo2.bibliotheque.controller;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.poo2.bibliotheque.dao.DaoException;
import org.poo2.bibliotheque.dao.LivreDaoJdbc;
import org.poo2.bibliotheque.model.Livre;
import org.poo2.bibliotheque.service.LivreService;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur de la vue livre-view.fxml : relie les composants graphiques au service.
 * Les champs @FXML portent le même nom que les fx:id du fichier FXML.
 */
public class LivreController {

    @FXML private TableView<Livre> tableLivres;
    @FXML private TableColumn<Livre, Integer> colId;
    @FXML private TableColumn<Livre, String> colIsbn;
    @FXML private TableColumn<Livre, String> colTitre;
    @FXML private TableColumn<Livre, String> colAuteur;
    @FXML private TableColumn<Livre, Integer> colAnnee;
    @FXML private TableColumn<Livre, String> colDisponible;

    @FXML private TextField txtRecherche;
    @FXML private TextField txtIsbn;
    @FXML private TextField txtTitre;
    @FXML private TextField txtAuteur;
    @FXML private TextField txtAnnee;
    @FXML private CheckBox chkDisponible;

    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Label lblStatut;

    private final LivreService service = new LivreService(new LivreDaoJdbc());
    private final ObservableList<Livre> livres = FXCollections.observableArrayList();

    /** Appelée automatiquement par FXMLLoader, une fois les champs @FXML injectés. */
    @FXML
    private void initialize() {
        // Chaque colonne indique comment lire sa valeur dans un Livre
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colIsbn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIsbn()));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colAuteur.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuteur()));
        colAnnee.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnnee()));
        colDisponible.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().isDisponible() ? "Oui" : "Non"));
        tableLivres.setItems(livres);

        // Clic sur une ligne : on recopie le livre dans le formulaire
        tableLivres.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, choisi) -> afficherDansFormulaire(choisi));

        // Modifier et Supprimer ne sont actifs que si une ligne est sélectionnée
        btnModifier.disableProperty().bind(tableLivres.getSelectionModel().selectedItemProperty().isNull());
        btnSupprimer.disableProperty().bind(tableLivres.getSelectionModel().selectedItemProperty().isNull());

        // Recherche à chaque frappe
        txtRecherche.textProperty().addListener((obs, ancien, texte) -> charger(texte));

        charger("");
    }

    // ------------------------------------------------------------------ actions des boutons

    @FXML
    private void onAjouter() {
        try {
            Livre livre = service.ajouter(lireFormulaire(new Livre()));
            charger(txtRecherche.getText());
            tableLivres.getSelectionModel().select(trouverDansTable(livre.getId()));
            statut("Livre « " + livre.getTitre() + " » ajouté (id " + livre.getId() + ").", false);
        } catch (IllegalArgumentException | DaoException e) {
            erreur(e.getMessage());
        }
    }

    @FXML
    private void onModifier() {
        Livre choisi = tableLivres.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        try {
            Livre modifie = lireFormulaire(new Livre());
            modifie.setId(choisi.getId());
            service.modifier(modifie);
            charger(txtRecherche.getText());
            tableLivres.getSelectionModel().select(trouverDansTable(modifie.getId()));
            statut("Livre « " + modifie.getTitre() + " » modifié.", false);
        } catch (IllegalArgumentException | DaoException e) {
            erreur(e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        Livre choisi = tableLivres.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        // Boutons nommés en français, quelle que soit la langue du système
        ButtonType boutonSupprimer = new ButtonType("Supprimer", ButtonBar.ButtonData.OK_DONE);
        ButtonType boutonAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement « " + choisi.getTitre() + " » ?",
                boutonSupprimer, boutonAnnuler);
        confirmation.setTitle("Confirmer la suppression");
        confirmation.setHeaderText(null);
        Optional<ButtonType> reponse = confirmation.showAndWait();
        if (reponse.isEmpty() || reponse.get() != boutonSupprimer) {
            return;
        }
        try {
            service.supprimer(choisi.getId());
            charger(txtRecherche.getText());
            viderFormulaire();
            statut("Livre « " + choisi.getTitre() + " » supprimé.", false);
        } catch (DaoException e) {
            erreur(e.getMessage());
        }
    }

    @FXML
    private void onVider() {
        tableLivres.getSelectionModel().clearSelection();
        viderFormulaire();
        statut("Formulaire vidé : saisissez un nouveau livre.", false);
    }

    @FXML
    private void onActualiser() {
        charger(txtRecherche.getText());
    }

    // ------------------------------------------------------------------ utilitaires

    private void charger(String motCle) {
        try {
            List<Livre> resultat = service.rechercher(motCle);
            livres.setAll(resultat);
            statut(resultat.size() + " livre(s) affiché(s).", false);
        } catch (DaoException e) {
            livres.clear();
            statut("Connexion à la base impossible : vérifiez PostgreSQL et db.properties.", true);
            // l'alerte s'affiche une fois la fenêtre ouverte
            Platform.runLater(() -> erreur(e.getMessage()));
        }
    }

    private Livre lireFormulaire(Livre livre) {
        livre.setIsbn(txtIsbn.getText());
        livre.setTitre(txtTitre.getText());
        livre.setAuteur(txtAuteur.getText());
        livre.setDisponible(chkDisponible.isSelected());
        String annee = txtAnnee.getText().trim();
        if (annee.isEmpty()) {
            throw new IllegalArgumentException("L'année est obligatoire.");
        }
        try {
            livre.setAnnee(Integer.parseInt(annee));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("L'année doit être un nombre entier (ex. 2018).");
        }
        return livre;
    }

    private void afficherDansFormulaire(Livre livre) {
        if (livre == null) {
            return;
        }
        txtIsbn.setText(livre.getIsbn());
        txtTitre.setText(livre.getTitre());
        txtAuteur.setText(livre.getAuteur());
        txtAnnee.setText(String.valueOf(livre.getAnnee()));
        chkDisponible.setSelected(livre.isDisponible());
    }

    private void viderFormulaire() {
        txtIsbn.clear();
        txtTitre.clear();
        txtAuteur.clear();
        txtAnnee.clear();
        chkDisponible.setSelected(true);
        txtIsbn.requestFocus();
    }

    private Livre trouverDansTable(int id) {
        return livres.stream().filter(l -> l.getId() == id).findFirst().orElse(null);
    }

    private void statut(String message, boolean estErreur) {
        lblStatut.setText(message);
        lblStatut.getStyleClass().removeAll("statut-erreur");
        if (estErreur) {
            lblStatut.getStyleClass().add("statut-erreur");
        }
    }

    private void erreur(String message) {
        statut(message, true);
        Alert alerte = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }
}
