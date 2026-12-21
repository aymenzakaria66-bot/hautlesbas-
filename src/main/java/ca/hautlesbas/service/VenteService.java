package ca.hautlesbas.service;

import ca.hautlesbas.exception.ConflictException;
import ca.hautlesbas.exception.NotFoundException;
import ca.hautlesbas.exception.ValidationException;
import ca.hautlesbas.model.Chaussette;
import ca.hautlesbas.model.Vente;
import ca.hautlesbas.repository.ChaussetteRepository;
import ca.hautlesbas.repository.VenteRepository;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class VenteService {

    private final VenteRepository venteRepository;
    private final ChaussetteRepository chaussetteRepository;

    public VenteService(VenteRepository venteRepository, ChaussetteRepository chaussetteRepository) {
        this.venteRepository = venteRepository;
        this.chaussetteRepository = chaussetteRepository;
    }

    public Vente creer(Vente vente) throws SQLException {
        if (vente == null || vente.getClient() == null || vente.getClient().isBlank()) {
            throw new ValidationException("le client peut pas être vide");
        }




        verifierChaussettes(vente.getChaussettes());

        vente.setDate(LocalDate.now());
        int venteId = venteRepository.ajouterVente(vente);

        for (Chaussette chaussette : vente.getChaussettes()) {
            venteRepository.lierChaussette(venteId, chaussette.getId());
        }
        return venteRepository.trouverParId(venteId);
    }

    public Vente ajouterChaussettes(int venteId, Vente demande) throws SQLException {
        if (venteRepository.trouverParId(venteId) == null) {
            throw new NotFoundException("la vente" + venteId + " est introuvable");
        }
        if (demande == null || demande.getChaussettes().isEmpty()) {
            throw new ValidationException("il faut au moins une chaussette a ajouté");
        }

        verifierChaussettes(demande.getChaussettes());

        for (Chaussette chaussette : demande.getChaussettes()) {
            venteRepository.lierChaussette(venteId, chaussette.getId());
        }
        return venteRepository.trouverParId(venteId);
    }

    public void annuler(int venteId) throws SQLException {
        int lignesSupprimees = venteRepository.supprimerVente(venteId);
        if (lignesSupprimees == 0) {
            throw new NotFoundException("la vente" + venteId + " est introuvable");
        }
    }

    public List<Vente> lister() throws SQLException {
        return venteRepository.trouverToutes();
    }

    public List<Vente> rechercherEntre(LocalDate debut, LocalDate fin) throws SQLException {
        if (fin.isBefore(debut)) {
            throw new ValidationException("la date de fin doit être après la date de début");
        }


        return venteRepository.trouverEntre(debut, fin);
    }

    private void verifierChaussettes(Set<Chaussette> chaussettes) throws SQLException {
        for (Chaussette chaussette : chaussettes) {
            int id = chaussette.getId();
            if (!chaussetteRepository.existe(id)) {
                throw new NotFoundException("la chaussette" + id + " est introuvable");
            }
            if (!chaussetteRepository.estDisponible(id)) {
                throw new ConflictException("la chaussette" + id + " est déjà vendu");
            }
        }
    }
}