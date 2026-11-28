package org.poo2.bibliotheque.dao;

import org.poo2.bibliotheque.model.Livre;
import org.poo2.bibliotheque.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation JDBC du DAO pour PostgreSQL.
 * Règles : toujours des PreparedStatement (jamais de concaténation SQL),
 * et try-with-resources pour fermer connexion, requête et résultat.
 */
public class LivreDaoJdbc implements LivreDao {

    private static final String COLONNES = "id, isbn, titre, auteur, annee, disponible";
    private static final String VIOLATION_UNICITE = "23505";   // code SQLSTATE de PostgreSQL

    @Override
    public List<Livre> trouverTous() {
        String sql = "SELECT " + COLONNES + " FROM livre ORDER BY titre";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Livre> livres = new ArrayList<>();
            while (rs.next()) {
                livres.add(versLivre(rs));
            }
            return livres;
        } catch (SQLException e) {
            throw new DaoException("Lecture des livres impossible : " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Livre> trouverParId(int id) {
        String sql = "SELECT " + COLONNES + " FROM livre WHERE id = ?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versLivre(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du livre " + id + " impossible : " + e.getMessage(), e);
        }
    }

    @Override
    public List<Livre> rechercher(String motCle) {
        String sql = "SELECT " + COLONNES + " FROM livre "
                   + "WHERE titre ILIKE ? OR auteur ILIKE ? OR isbn ILIKE ? ORDER BY titre";
        String motif = "%" + motCle.trim() + "%";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);
            try (ResultSet rs = ps.executeQuery()) {
                List<Livre> livres = new ArrayList<>();
                while (rs.next()) {
                    livres.add(versLivre(rs));
                }
                return livres;
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche impossible : " + e.getMessage(), e);
        }
    }

    @Override
    public Livre ajouter(Livre livre) {
        String sql = "INSERT INTO livre (isbn, titre, auteur, annee, disponible) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql, new String[] {"id"})) {
            remplir(ps, livre);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    livre.setId(cles.getInt(1));
                }
            }
            return livre;
        } catch (SQLException e) {
            throw traduire(e, "Ajout impossible");
        }
    }

    @Override
    public boolean modifier(Livre livre) {
        String sql = "UPDATE livre SET isbn = ?, titre = ?, auteur = ?, annee = ?, disponible = ? "
                   + "WHERE id = ?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, livre);
            ps.setInt(6, livre.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw traduire(e, "Modification impossible");
        }
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM livre WHERE id = ?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Suppression impossible : " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ utilitaires

    /** Convertit la ligne courante du ResultSet en objet Livre (mapping relationnel → objet). */
    private Livre versLivre(ResultSet rs) throws SQLException {
        return new Livre(
                rs.getInt("id"),
                rs.getString("isbn"),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getInt("annee"),
                rs.getBoolean("disponible"));
    }

    /** Remplit les paramètres 1 à 5, communs à INSERT et UPDATE. */
    private void remplir(PreparedStatement ps, Livre livre) throws SQLException {
        ps.setString(1, livre.getIsbn().trim());
        ps.setString(2, livre.getTitre().trim());
        ps.setString(3, livre.getAuteur().trim());
        ps.setInt(4, livre.getAnnee());
        ps.setBoolean(5, livre.isDisponible());
    }

    private DaoException traduire(SQLException e, String contexte) {
        if (VIOLATION_UNICITE.equals(e.getSQLState())) {
            return new DaoException("Un livre avec cet ISBN existe déjà.", e);
        }
        return new DaoException(contexte + " : " + e.getMessage(), e);
    }
}
