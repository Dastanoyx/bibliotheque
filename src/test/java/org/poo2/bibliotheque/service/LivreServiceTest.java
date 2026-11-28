package org.poo2.bibliotheque.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.poo2.bibliotheque.dao.DaoException;
import org.poo2.bibliotheque.dao.LivreDao;
import org.poo2.bibliotheque.model.Livre;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests du service SANS base de données : on lui donne un faux DAO en mémoire.
 * C'est l'intérêt du patron DAO (même idée que FauxMoyenPaiement à la séance 4).
 */
class LivreServiceTest {

    /** Faux DAO : une simple liste en mémoire. */
    static class FauxLivreDao implements LivreDao {
        final List<Livre> livres = new ArrayList<>();
        int appelsAjouter = 0;
        private int prochainId = 1;

        @Override public List<Livre> trouverTous() { return new ArrayList<>(livres); }

        @Override public Optional<Livre> trouverParId(int id) {
            return livres.stream().filter(l -> l.getId() == id).findFirst();
        }

        @Override public List<Livre> rechercher(String motCle) {
            String m = motCle.toLowerCase();
            return livres.stream().filter(l -> l.getTitre().toLowerCase().contains(m)).toList();
        }

        @Override public Livre ajouter(Livre livre) {
            appelsAjouter++;
            livre.setId(prochainId++);
            livres.add(livre);
            return livre;
        }

        @Override public boolean modifier(Livre livre) {
            for (int i = 0; i < livres.size(); i++) {
                if (livres.get(i).getId() == livre.getId()) {
                    livres.set(i, livre);
                    return true;
                }
            }
            return false;
        }

        @Override public boolean supprimer(int id) {
            return livres.removeIf(l -> l.getId() == id);
        }
    }

    private FauxLivreDao dao;
    private LivreService service;

    @BeforeEach
    void preparer() {
        dao = new FauxLivreDao();
        service = new LivreService(dao);
    }

    private static Livre livreValide() {
        return new Livre("978-0134685991", "Effective Java", "Joshua Bloch", 2018, true);
    }

    @Test
    void ajouter_livreValide_recoitUnIdentifiant() {
        Livre ajoute = service.ajouter(livreValide());
        assertEquals(1, ajoute.getId());
        assertEquals(1, dao.livres.size());
    }

    @Test
    void ajouter_titreVide_leveExceptionSansAppelerLeDao() {
        Livre livre = livreValide();
        livre.setTitre("   ");
        assertThrows(IllegalArgumentException.class, () -> service.ajouter(livre));
        assertEquals(0, dao.appelsAjouter, "la base ne doit pas être appelée");
    }

    @ParameterizedTest
    @ValueSource(ints = {1449, 3000})
    void ajouter_anneeHorsLimites_leveException(int annee) {
        Livre livre = livreValide();
        livre.setAnnee(annee);
        assertThrows(IllegalArgumentException.class, () -> service.ajouter(livre));
    }

    @Test
    void rechercher_motCleVide_retourneTousLesLivres() {
        service.ajouter(livreValide());
        service.ajouter(new Livre("978-0132350884", "Clean Code", "Robert C. Martin", 2008, true));
        assertEquals(2, service.rechercher(" ").size());
        assertEquals(1, service.rechercher("clean").size());
    }

    @Test
    void modifier_livreExistant_metAJour() {
        Livre livre = service.ajouter(livreValide());
        livre.setDisponible(false);
        service.modifier(livre);
        assertFalse(dao.trouverParId(livre.getId()).orElseThrow().isDisponible());
    }

    @Test
    void modifier_livreSansIdentifiant_leveException() {
        assertThrows(IllegalArgumentException.class, () -> service.modifier(livreValide()));
    }

    @Test
    void supprimer_livreInexistant_leveDaoException() {
        assertThrows(DaoException.class, () -> service.supprimer(42));
    }
}
