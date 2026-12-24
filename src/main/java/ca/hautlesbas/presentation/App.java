package ca.hautlesbas.presentation;

import ca.hautlesbas.donnees.BaseDeDonneesUtil;
import ca.hautlesbas.donnees.ChaussetteDAO;
import ca.hautlesbas.donnees.VenteDAO;
import ca.hautlesbas.metier.ChaussetteService;
import ca.hautlesbas.metier.VenteService;
import ca.hautlesbas.presentation.controleurs.ChaussetteController;
import ca.hautlesbas.presentation.controleurs.VenteController;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpServer;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.net.InetSocketAddress;

public class App {

    public static void main(String[] args) throws IOException {
        HikariDataSource dataSource = BaseDeDonneesUtil.creerDataSource();
        BaseDeDonneesUtil.initialiserSchema(dataSource);

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        ChaussetteDAO chaussetteRepository = new ChaussetteDAO(dataSource);


        VenteDAO venteRepository = new VenteDAO(dataSource);

        ChaussetteService chaussetteService = new ChaussetteService(chaussetteRepository);


        VenteService venteService = new VenteService(venteRepository, chaussetteRepository);



        ChaussetteController chaussetteController = new ChaussetteController(chaussetteService, mapper);
        VenteController venteController = new VenteController(venteService, mapper);

        HttpServer serveur = HttpServer.create(new InetSocketAddress(8000), 0);
        serveur.createContext("/chaussettes", chaussetteController);


        serveur.createContext("/ventes", venteController);
        serveur.setExecutor(null);
        serveur.start();

        System.out.println("serveur demarre sur le port 8000");
    }
}