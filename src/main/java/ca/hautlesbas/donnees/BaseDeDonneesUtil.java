package ca.hautlesbas.donnees;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class BaseDeDonneesUtil {
    public static HikariDataSource creerDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:./data/hautlesbas");
        config.setUsername("zk");
        config.setPassword("details");
        return new HikariDataSource(config);
    }

    public static void initialiserSchema(HikariDataSource dataSource) {
        String tableVente = "CREATE TABLE IF NOT EXISTS vente ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "date_vente DATE NOT NULL,"
                + "client VARCHAR(255) NOT NULL"
                + ")";

        String tableChaussette = "CREATE TABLE IF NOT EXISTS chaussette ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "taille VARCHAR(10) NOT NULL,"
                + "couleur VARCHAR(100) NOT NULL,"
                + "tissu VARCHAR(100) NOT NULL,"
                + "prix DOUBLE NOT NULL,"
                + "vente_id INT,"
                + "FOREIGN KEY (vente_id) REFERENCES vente(id)"
                + ")";

        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
                statement.execute(tableVente);
                statement.execute(tableChaussette);
        } catch (SQLException e) {
            throw new RuntimeException("creation de tables non-possible : ", e);
        }
    }
}
