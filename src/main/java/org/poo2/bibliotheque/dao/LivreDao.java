package org.poo2.bibliotheque.dao;

import org.poo2.bibliotheque.model.Livre;

import java.util.List;
import java.util.Optional;

/**
 * Contrat d'accès aux livres (patron DAO). Le service et l'interface graphique ne connaissent
 * que cette interface : on peut changer de base de données, ou utiliser un faux DAO en test.
 */
public interface LivreDao {

    List<Livre> trouverTous();

    Optional<Livre> trouverParId(int id);

    List<Livre> rechercher(String motCle);

    /** Insère le livre et retourne le même objet, complété avec l'identifiant généré. */
    Livre ajouter(Livre livre);

    /** @return false si aucun livre ne porte cet identifiant */
    boolean modifier(Livre livre);

    /** @return false si aucun livre ne porte cet identifiant */
    boolean supprimer(int id);
}
