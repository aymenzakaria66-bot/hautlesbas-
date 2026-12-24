package ca.hautlesbas.donnees;

import ca.hautlesbas.donnees.modeles.Chaussette;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChaussetteDAO {

    private final DataSource dataSource;

    public ChaussetteDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Chaussette ajouter(Chaussette chaussette) throws SQLException {
        String sql = "INSERT INTO chaussette (taille, couleur, tissu, prix) VALUES (?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            prestatement.setString(1, chaussette.getTaille());
            prestatement.setString(2, chaussette.getCouleur());
            prestatement.setString(3, chaussette.getTissu());
            prestatement.setDouble(4, chaussette.getPrix());
            prestatement.executeUpdate();

            ResultSet cles = prestatement.getGeneratedKeys();

            cles.next();
            chaussette.setId(cles.getInt(1));
            return chaussette;
        }
    }

    public void modifier(Chaussette chaussette) throws SQLException {
        String sql = "UPDATE chaussette SET taille = ?, couleur = ?, tissu = ?, prix = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setString(1, chaussette.getTaille());
            prestatement.setString(2, chaussette.getCouleur());
            prestatement.setString(3, chaussette.getTissu());
            prestatement.setDouble(4, chaussette.getPrix());
            prestatement.setInt(5, chaussette.getId());
            prestatement.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM chaussette WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setInt(1, id);
            prestatement.executeUpdate();
        }
    }

    public boolean existe(int id) throws SQLException {
        String sql = "SELECT id FROM chaussette WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setInt(1, id);
            ResultSet resultat = prestatement.executeQuery();
            return resultat.next();
        }
    }

    public boolean estDisponible(int id) throws SQLException {
        String sql = "SELECT id FROM chaussette WHERE id = ? AND vente_id IS NULL";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            prestatement.setInt(1, id);
            ResultSet resultat = prestatement.executeQuery();
            return resultat.next();
        }
    }
    public List<Chaussette> trouverDisponibles(String couleur, String taille) throws SQLException {
        String sql = "SELECT * FROM chaussette WHERE vente_id IS NULL";
        if (couleur != null) {
            sql += " AND couleur = ?";
        }
        if (taille != null) {
            sql += " AND taille = ?";
        }

        List<Chaussette> chaussettes = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement prestatement = connection.prepareStatement(sql)) {
            int position = 1;
            if (couleur != null) {
                prestatement.setString(position, couleur);
                position++;
            }
            if (taille != null) {
                prestatement.setString(position, taille);
            }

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