package ca.hautlesbas.donnees;

import ca.hautlesbas.donnees.modeles.Chaussette;
import ca.hautlesbas.donnees.modeles.Vente;
import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class VenteDAO {

    private final DataSource dataSource;

    public VenteDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int ajouterVente(Vente vente) throws SQLException {
        String sql = "INSERT INTO vente (date_vente, client) VALUES (?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            prestatement.setDate(1, Date.valueOf(vente.getDate()));
            prestatement.setString(2, vente.getClient());
            prestatement.executeUpdate();

            ResultSet cles = prestatement.getGeneratedKeys();
            cles.next();
            return cles.getInt(1);
        }
    }

    public void lierChaussette(int venteId, int chaussetteId) throws SQLException {
        String sql = "UPDATE chaussette SET vente_id = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setInt(1, venteId);
            prestatement.setInt(2, chaussetteId);
            prestatement.executeUpdate();
        }
    }

    public int supprimerVente(int venteId) throws SQLException {
        String sqlRemettre = "UPDATE chaussette SET vente_id = NULL WHERE vente_id = ?";
        String sqlSupprimer = "DELETE FROM vente WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatementRemettre = connection.prepareStatement(sqlRemettre);
             PreparedStatement prestatementSupprimer = connection.prepareStatement(sqlSupprimer)) {
            prestatementRemettre.setInt(1, venteId);
            prestatementRemettre.executeUpdate();

            prestatementSupprimer.setInt(1, venteId);
            return prestatementSupprimer.executeUpdate();
        }
    }

    public Vente trouverParId(int venteId) throws SQLException {
        String sql = "SELECT * FROM vente WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setInt(1, venteId);
            ResultSet resultat = prestatement.executeQuery();
            if (resultat.next()) {
                return lireVente(resultat);
            }
            return null;
        }
    }

    public List<Vente> trouverToutes() throws SQLException {
        String sql = "SELECT * FROM vente";
        List<Vente> ventes = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            ResultSet resultat = prestatement.executeQuery();
            while (resultat.next()) {
                ventes.add(lireVente(resultat));
            }
        }
        return ventes;
    }

    public List<Vente> trouverEntre(LocalDate debut, LocalDate fin) throws SQLException {
        String sql = "SELECT * FROM vente WHERE date_vente BETWEEN ? AND ? ORDER BY date_vente";
        List<Vente> ventes = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setDate(1, Date.valueOf(debut));



            prestatement.setDate(2, Date.valueOf(fin));
            ResultSet resultat = prestatement.executeQuery();
            while (resultat.next()) {
                ventes.add(lireVente(resultat));
            }
        }
        return ventes;
    }

    private Vente lireVente(ResultSet resultat) throws SQLException {
        Vente vente = new Vente();
        vente.setId(resultat.getInt("id"));
        vente.setDate(resultat.getDate("date_vente").toLocalDate());
        vente.setClient(resultat.getString("client"));
        vente.setChaussettes(trouverChaussettesDeVente(vente.getId()));
        return vente;
    }

    private Set<Chaussette> trouverChaussettesDeVente(int venteId) throws SQLException {
        String sql = "SELECT * FROM chaussette WHERE vente_id = ?";
        Set<Chaussette> chaussettes = new LinkedHashSet<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {

             prestatement.setInt(1, venteId);

             ResultSet resultat = prestatement.executeQuery();
             while (resultat.next()) {
                Chaussette chaussette = new Chaussette();
                chaussette.setId(resultat.getInt("id"));
                chaussette.setTaille(resultat.getString("taille"));
                chaussette.setCouleur(resultat.getString("couleur"));
                chaussette.setTissu(resultat.getString("tissu"));
                chaussette.setPrix(resultat.getDouble("prix"));
                chaussettes.add(chaussette);
            }
        }
        return chaussettes;
    }
}