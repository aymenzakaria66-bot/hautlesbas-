package ca.hautlesbas.presentation;

import ca.hautlesbas.config.Database;
import ca.hautlesbas.presentation.controleurs.ChaussetteController;
import ca.hautlesbas.presentation.controleurs.VenteController;
import ca.hautlesbas.repository.ChaussetteRepository;
import ca.hautlesbas.repository.VenteRepository;
import ca.hautlesbas.service.ChaussetteService;
import ca.hautlesbas.service.VenteService;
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
        HikariDataSource dataSource = Database.creerDataSource();
        Database.initialiserSchema(dataSource);

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        ChaussetteRepository chaussetteRepository = new ChaussetteRepository(dataSource);
        VenteRepository venteRepository = new VenteRepository(dataSource);

        ChaussetteService chaussetteService = new ChaussetteService(chaussetteRepository);
        VenteService venteService = new VenteService(venteRepository, chaussetteRepository);

        ChaussetteController chaussetteController = new ChaussetteController(chaussetteService, mapper);
        VenteController venteController = new VenteController(venteService, mapper);

        HttpServer serveur = HttpServer.create(new InetSocketAddress(8000), 0);
        serveur.createContext("/nchaussettes", chaussetteController);
        serveur.createContext("/nventes", venteController);
        serveur.setExecutor(null);
        serveur.start();

        System.out.println("serveur demarre sur le port 8000");
    }
}