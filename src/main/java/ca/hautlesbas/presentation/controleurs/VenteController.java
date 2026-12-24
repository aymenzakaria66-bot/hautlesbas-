package ca.hautlesbas.presentation.controleurs;

import ca.hautlesbas.donnees.modeles.Vente;
import ca.hautlesbas.metier.VenteService;
import ca.hautlesbas.metier.exceptions.ConflictException;
import ca.hautlesbas.metier.exceptions.NotFoundException;
import ca.hautlesbas.metier.exceptions.ValidationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class VenteController implements HttpHandler {

    private final VenteService venteService;
    private final ObjectMapper mapper;

    public VenteController(VenteService venteService, ObjectMapper mapper) {
        this.venteService = venteService;
        this.mapper = mapper;
    }

    @Override
    public void handle(HttpExchange echange) throws IOException {
        String typeRequete = echange.getRequestMethod();
        try {
            switch (typeRequete) {
                case "GET":
                    String filtre = echange.getRequestURI().getQuery();
                    if (filtre != null && filtre.contains("from=")) {
                        rechercherVentes(echange, filtre);
                    } else {
                        listerVentes(echange);
                    }
                    break;
                case "POST":
                    creerVente(echange);
                    break;
                case "PATCH":
                    ajouterChaussettes(echange);
                    break;
                case "DELETE":
                    annulerVente(echange);
                    break;
                default:
                    envoyerTexte(echange, 405, "Méthode non permise");
                    break;
            }
        } catch (ValidationException | NumberFormatException | DateTimeParseException | JsonProcessingException e) {
            envoyerTexte(echange, 400, "requête invalide : " + e.getMessage());
        } catch (NotFoundException e) {
            envoyerTexte(echange, 404, e.getMessage());
        } catch (ConflictException e) {
            envoyerTexte(echange, 409, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            envoyerTexte(echange, 500, "erreur du serveur");
        }
    }

   private void creerVente(HttpExchange echange) throws Exception {
        InputStreamReader lecteur = new InputStreamReader(echange.getRequestBody(), StandardCharsets.UTF_8);
        Vente vente = mapper.readValue(lecteur, Vente.class);

        Vente venteCreee = venteService.creer(vente);
        envoyerJson(echange, 201, venteCreee);
    }

    private void ajouterChaussettes(HttpExchange echange) throws Exception {
        int id = lireId(echange);
        InputStreamReader lecteur = new InputStreamReader(echange.getRequestBody(), StandardCharsets.UTF_8);
        Vente demande = mapper.readValue(lecteur, Vente.class);

        Vente venteModifiee = venteService.ajouterChaussettes(id, demande);
        envoyerJson(echange, 200, venteModifiee);
    }

    private void annulerVente(HttpExchange echange) throws Exception {
        int id = lireId(echange);
        venteService.annuler(id);

        echange.sendResponseHeaders(200, -1);
        echange.close();
    }

    private void listerVentes(HttpExchange echange) throws Exception {
        List<Vente> ventes = venteService.lister();
        envoyerJson(echange, 200, ventes);
    }

    private void rechercherVentes(HttpExchange echange, String filtre) throws Exception {
        String[] parametres = filtre.split("&");
        LocalDate debut = LocalDate.parse(parametres[0].split("=")[1]);
        LocalDate fin = LocalDate.parse(parametres[1].split("=")[1]);

        List<Vente> ventes = venteService.rechercherEntre(debut, fin);
        envoyerJson(echange, 200, ventes);
    }

    private int lireId(HttpExchange echange) {
        String[] morceaux = echange.getRequestURI().getPath().split("/");
        return Integer.parseInt(morceaux[2]);
    }

    private void envoyerJson(HttpExchange echange, int code, Object objet) throws IOException {
        String reponse = mapper.writeValueAsString(objet);
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(code, reponseEncodee.length);
        OutputStream os = echange.getResponseBody();
        os.write(reponseEncodee);
        os.close();
    }

    private void envoyerTexte(HttpExchange echange, int code, String message) throws IOException {
        byte[] reponseEncodee = message.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        echange.sendResponseHeaders(code, reponseEncodee.length);
        OutputStream os = echange.getResponseBody();
        os.write(reponseEncodee);
        os.close();
    }
}