package org.poo2.bibliotheque.model;

/**
 * Un livre de la bibliothèque : correspond à une ligne de la table « livre ».
 */
public class Livre {

    private int id;              // 0 tant que le livre n'est pas enregistré en base
    private String isbn;
    private String titre;
    private String auteur;
    private int annee;
    private boolean disponible = true;

    public Livre() {
    }

    public Livre(String isbn, String titre, String auteur, int annee, boolean disponible) {
        this(0, isbn, titre, auteur, annee, disponible);
    }

    public Livre(int id, String isbn, String titre, String auteur, int annee, boolean disponible) {
        this.id = id;
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.annee = annee;
        this.disponible = disponible;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return "#" + id + " " + titre + " (" + auteur + ", " + annee + ")";
    }
}
