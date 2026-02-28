package repository;

import domain.Comanda;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComandaDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/comenzi.db";

    public ComandaDBRepository() throws SQLException {
        openConnection();
        createTable();
    }

    private void openConnection() throws SQLException {
        SQLiteDataSource ds = new SQLiteDataSource();
        ds.setUrl(DB_URL);
        if (connection == null || connection.isClosed()) {
            connection = ds.getConnection();
        }
    }

    private void createTable() {
        String createSQL = "CREATE TABLE IF NOT EXISTS comenzi (" +
                "idComanda INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idProdus INTEGER NOT NULL, " +
                "cantitate INTEGER NOT NULL);";
        try (Statement createStatement = connection.createStatement()) {
            createStatement.execute(createSQL);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului comenzi", e);
        }
    }

    public void addComanda(Comanda comanda) {
        String query = "INSERT INTO comenzi (idProdus, cantitate) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, comanda.getIdProdus());
            statement.setInt(2, comanda.getCantitate());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int idComanda = generatedKeys.getInt(1);
                    comanda.setIdComanda(idComanda);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adăugarea comenzii în baza de date", e);
        }
    }

    public List<Comanda> findAll() {
        List<Comanda> comenzi = new ArrayList<>();
        String query = "SELECT * FROM comenzi";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int idComanda = resultSet.getInt("idComanda");
                int idProdus = resultSet.getInt("idProdus");
                int cantitate = resultSet.getInt("cantitate");
                Comanda comanda = new Comanda(idProdus, cantitate);
                comanda.setIdComanda(idComanda);
                comenzi.add(comanda);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la obținerea comenzilor din baza de date", e);
        }
        return comenzi;
    }

    public Comanda findById(int idComanda) {
        String query = "SELECT * FROM comenzi WHERE idComanda = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, idComanda);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int idProdus = resultSet.getInt("idProdus");
                    int cantitate = resultSet.getInt("cantitate");
                    Comanda comanda = new Comanda(idProdus, cantitate);
                    comanda.setIdComanda(idComanda);
                    return comanda;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea comenzii în baza de date", e);
        }
        return null;
    }

    public void deleteComanda(int idComanda) {
        String query = "DELETE FROM comenzi WHERE idComanda = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, idComanda);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la ștergerea comenzii din baza de date", e);
        }
    }

    public void updateComanda(Comanda comanda) {
        String query = "UPDATE comenzi SET idProdus = ?, cantitate = ? WHERE idComanda = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, comanda.getIdProdus());
            statement.setInt(2, comanda.getCantitate());
            statement.setInt(3, comanda.getIdComanda());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea comenzii în baza de date", e);
        }
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("Eroare la închiderea conexiunii: " + e.getMessage());
            }
        }
    }
}
