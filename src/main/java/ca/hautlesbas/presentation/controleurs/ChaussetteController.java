package ca.hautlesbas.presentation.controleurs;

import ca.hautlesbas.donnees.modeles.Chaussette;
import ca.hautlesbas.metier.ChaussetteService;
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
import java.util.List;

public class ChaussetteController implements HttpHandler {

    private final ChaussetteService chaussetteService;
    private final ObjectMapper mapper;

    public ChaussetteController(ChaussetteService chaussetteService, ObjectMapper mapper) {
        this.chaussetteService = chaussetteService;
        this.mapper = mapper;
    }

    @Override
    public void handle(HttpExchange echange) throws IOException {
        String typeRequete = echange.getRequestMethod();
        try {
            switch (typeRequete) {
                case "GET":
                    listerChaussettes(echange);
                    break;
                case "POST":
                    ajouterChaussette(echange);
                    break;
                case "PUT":
                    modifierChaussette(echange);
                    break;
                case "DELETE":
                    supprimerChaussette(echange);
                    break;
                default:
                    envoyerTexte(echange, 405, "la methode est pas permise");
                    break;
            }
        } catch (ValidationException | NumberFormatException | JsonProcessingException e) {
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

    private void ajouterChaussette(HttpExchange echange) throws Exception {
        InputStreamReader lecteur = new InputStreamReader(echange.getRequestBody(), StandardCharsets.UTF_8);
        Chaussette chaussette = mapper.readValue(lecteur, Chaussette.class);

        Chaussette chaussetteAjoutee = chaussetteService.ajouter(chaussette);
        envoyerJson(echange, 201, chaussetteAjoutee);
    }

    private void modifierChaussette(HttpExchange echange) throws Exception {
        int id = lireId(echange);
        InputStreamReader lecteur = new InputStreamReader(echange.getRequestBody(), StandardCharsets.UTF_8);
        Chaussette chaussette = mapper.readValue(lecteur, Chaussette.class);

        Chaussette chaussetteModifiee = chaussetteService.modifier(id, chaussette);
        envoyerJson(echange, 200, chaussetteModifiee);
    }

    private void supprimerChaussette(HttpExchange echange) throws Exception {
        int id = lireId(echange);
        chaussetteService.supprimer(id);

        echange.sendResponseHeaders(200, -1);
        echange.close();
    }

    private void listerChaussettes(HttpExchange echange) throws Exception {
        String couleur = null;



        String taille = null;

        String filtre = echange.getRequestURI().getQuery();
        if (filtre != null) {
            for (String parametre : filtre.split("&")) {
                String[] cleValeur = parametre.split("=");
                if (cleValeur.length == 2 && cleValeur[0].equals("couleur")) {
                    couleur = cleValeur[1];
                }
                if (cleValeur.length == 2 && cleValeur[0].equals("taille")) {
                    taille = cleValeur[1];
                }
            }
        }

        List<Chaussette> chaussettes = chaussetteService.rechercher(couleur, taille);
        envoyerJson(echange, 200, chaussettes);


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