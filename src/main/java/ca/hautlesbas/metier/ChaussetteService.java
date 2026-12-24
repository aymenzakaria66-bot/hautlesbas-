package ca.hautlesbas.metier;

import ca.hautlesbas.donnees.ChaussetteDAO;
import ca.hautlesbas.donnees.modeles.Chaussette;
import ca.hautlesbas.metier.exceptions.ConflictException;
import ca.hautlesbas.metier.exceptions.NotFoundException;
import ca.hautlesbas.metier.exceptions.ValidationException;
import java.sql.SQLException;
import java.util.List;

public class ChaussetteService {

    private final ChaussetteDAO chaussetteRepository;

    public ChaussetteService(ChaussetteDAO chaussetteRepository) {
        this.chaussetteRepository = chaussetteRepository;
    }

    public Chaussette ajouter(Chaussette chaussette) throws SQLException {
        valider(chaussette);
        return chaussetteRepository.ajouter(chaussette);
    }

    public Chaussette modifier(int id, Chaussette chaussette) throws SQLException {
        valider(chaussette);
        verifierDisponible(id);
        chaussette.setId(id);
        chaussetteRepository.modifier(chaussette);
        return chaussette;
    }

    public void supprimer(int id) throws SQLException {
        verifierDisponible(id);
        chaussetteRepository.supprimer(id);
    }

    public List<Chaussette> rechercher(String couleur, String taille) throws SQLException {
        if (couleur != null && couleur.isBlank()) {
            couleur = null;
        }
        if (taille != null && taille.isBlank()) {
            taille = null;
        }
        if (taille != null && estTailleValide(taille)) {
            throw new ValidationException("la taille doit être petit soit medium soit grand");
        }
        return chaussetteRepository.trouverDisponibles(couleur, taille);
    }

    private void verifierDisponible(int id) throws SQLException {
        if (!chaussetteRepository.existe(id)) {
            throw new NotFoundException("La chaussette " + id + " est introuvable");
        }
        if (!chaussetteRepository.estDisponible(id)) {
            throw new ConflictException("La chaussette " + id + " est déjà vendue");
        }
    }

    private void valider(Chaussette chaussette) {
        if (chaussette == null) {
            throw new ValidationException("le corps de la requête est vide");
        }
        if (chaussette.getTaille() == null || estTailleValide(chaussette.getTaille())) {
            throw new ValidationException("la taille doit être petit, medium ou grand");
        }
        if (chaussette.getCouleur() == null || chaussette.getCouleur().isBlank()) {
            throw new ValidationException("la couleur ne peut pas être vide");
        }
        if (chaussette.getTissu() == null || chaussette.getTissu().isBlank()) {
            throw new ValidationException("le tissu ne peut pas être vide");
        }
        if (chaussette.getPrix() <= 0) {
            throw new ValidationException("le prix doit être positif");
        }
    }

    private boolean estTailleValide(String taille) {
        return !taille.equals("petit") && !taille.equals("medium") && !taille.equals("grand");
    }
}