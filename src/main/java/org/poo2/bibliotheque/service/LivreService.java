package org.poo2.bibliotheque.service;

import org.poo2.bibliotheque.dao.DaoException;
import org.poo2.bibliotheque.dao.LivreDao;
import org.poo2.bibliotheque.model.Livre;

import java.time.Year;
import java.util.List;

/**
 * Règles métier : on valide AVANT d'aller en base de données.
 * Le service reçoit son DAO par le constructeur (injection de dépendance) :
 * en test, on lui passe un faux DAO en mémoire.
 */
public class LivreService {

    public static final int ANNEE_MIN = 1450;   // invention de l'imprimerie

    private final LivreDao dao;

    public LivreService(LivreDao dao) {
        this.dao = dao;
    }

    public List<Livre> lister() {
        return dao.trouverTous();
    }

    public List<Livre> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return dao.trouverTous();
        }
        return dao.rechercher(motCle);
    }

    public Livre ajouter(Livre livre) {
        valider(livre);
        return dao.ajouter(livre);
    }

    public void modifier(Livre livre) {
        if (livre.getId() <= 0) {
            throw new IllegalArgumentException("Sélectionnez d'abord un livre à modifier.");
        }
        valider(livre);
        if (!dao.modifier(livre)) {
            throw new DaoException("Ce livre n'existe plus dans la base.");
        }
    }

    public void supprimer(int id) {
        if (!dao.supprimer(id)) {
            throw new DaoException("Ce livre n'existe plus dans la base.");
        }
    }

    void valider(Livre livre) {
        if (estVide(livre.getIsbn())) {
            throw new IllegalArgumentException("L'ISBN est obligatoire.");
        }
        if (livre.getIsbn().trim().length() > 20) {
            throw new IllegalArgumentException("L'ISBN contient au plus 20 caractères.");
        }
        if (estVide(livre.getTitre())) {
            throw new IllegalArgumentException("Le titre est obligatoire.");
        }
        if (estVide(livre.getAuteur())) {
            throw new IllegalArgumentException("L'auteur est obligatoire.");
        }
        int anneeMax = Year.now().getValue();
        if (livre.getAnnee() < ANNEE_MIN || livre.getAnnee() > anneeMax) {
            throw new IllegalArgumentException(
                    "L'année doit être comprise entre " + ANNEE_MIN + " et " + anneeMax + ".");
        }
    }

    private static boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }
}
