package repository;

import domain.Produs;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdusDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/produse.db";

    public ProdusDBRepository() throws SQLException {
        openConnection();
        createTable();
        initData();
    }

    private void openConnection() throws SQLException {
        SQLiteDataSource ds = new SQLiteDataSource();
        ds.setUrl(DB_URL);
        if (connection == null || connection.isClosed()) {
            connection = ds.getConnection();
        }
    }

    private void createTable() {
        String createSQL = "CREATE TABLE IF NOT EXISTS produse (" +
                "idProdus INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nume TEXT NOT NULL, " +
                "pret REAL NOT NULL, " +
                "cantitate INTEGER NOT NULL);";
        try (Statement createStatement = connection.createStatement()) {
            createStatement.execute(createSQL);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului produse", e);
        }
    }

    private void initData() {
        if (countProducts() == 0) {
            addProdus(new Produs("Laptop", 3500.99, 10));
            addProdus(new Produs("Telefon", 1500.99, 50));
            addProdus(new Produs("Televizor", 2500.00, 5));
            addProdus(new Produs("Căști", 200.50, 100));
            addProdus(new Produs("Mouse", 75.25, 200));
        }
    }

    private int countProducts() {
        String countQuery = "SELECT COUNT(*) FROM produse";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(countQuery)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void addProdus(Produs produs) {
        String query = "INSERT INTO produse (nume, pret, cantitate) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, produs.getNume());
            statement.setDouble(2, produs.getPret());
            statement.setInt(3, produs.getCantitate());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adăugarea produsului în baza de date", e);
        }
    }

    public List<Produs> findAll() {
        List<Produs> produse = new ArrayList<>();
        String query = "SELECT * FROM produse";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int id = resultSet.getInt("idProdus");
                String nume = resultSet.getString("nume");
                double pret = resultSet.getDouble("pret");
                int cantitate = resultSet.getInt("cantitate");
                produse.add(new Produs(id, nume, pret, cantitate));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la obținerea produselor din baza de date", e);
        }
        return produse;
    }

    public void updateProdus(Produs produs) {
        String query = "UPDATE produse SET nume = ?, pret = ?, cantitate = ? WHERE idProdus = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, produs.getNume());
            statement.setDouble(2, produs.getPret());
            statement.setInt(3, produs.getCantitate());
            statement.setInt(4, produs.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea produsului în baza de date", e);
        }
    }

    public void deleteProdus(int id) {
        String query = "DELETE FROM produse WHERE idProdus = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la ștergerea produsului din baza de date", e);
        }
    }

    public Produs findById(int id) {
        String query = "SELECT * FROM produse WHERE idProdus = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int produsId = rs.getInt("idProdus");
                String nume = rs.getString("nume");
                double pret = rs.getDouble("pret");
                int cantitate = rs.getInt("cantitate");
                return new Produs(produsId, nume, pret, cantitate);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Produs> findByNameFragment(String nameFragment) {
        List<Produs> result = new ArrayList<>();
        String query = "SELECT * FROM produse WHERE nume LIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, "%" + nameFragment + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int id = resultSet.getInt("idProdus");
                    String nume = resultSet.getString("nume");
                    double pret = resultSet.getDouble("pret");
                    int cantitate = resultSet.getInt("cantitate");
                    result.add(new Produs(id, nume, pret, cantitate));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea produselor în baza de date", e);
        }
        return result;
    }

    public Produs getProdusById(int id) {
        String query = "SELECT * FROM produse WHERE idProdus = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String nume = resultSet.getString("nume");
                    double pret = resultSet.getDouble("pret");
                    int cantitate = resultSet.getInt("cantitate");
                    return new Produs(id, nume, pret, cantitate);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea produsului cu id-ul " + id + " în baza de date", e);
        }
        return null;
    }

    public void closeConnection() {
        if (connection != null)
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("Eroare la închiderea conexiunii: " + e.getMessage());
            }
    }
}
