package repository;

import domain.AgentDeVanzari;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AgentDBRepository {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:src/main/java/agenti.db";

    public AgentDBRepository() throws SQLException {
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
        String createSQL = "CREATE TABLE IF NOT EXISTS agenti (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nume TEXT UNIQUE, " +
                "parola TEXT);";
        try (Statement createStatement = connection.createStatement()) {
            createStatement.execute(createSQL);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelului agenti", e);
        }
    }

    public void addAgent(AgentDeVanzari agent) {
        String query = "INSERT OR IGNORE INTO agenti (nume, parola) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, agent.getNume());
            statement.setString(2, agent.getParola());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adăugarea agentului în baza de date", e);
        }
    }

    public List<AgentDeVanzari> getAllAgents() {
        List<AgentDeVanzari> agenti = new ArrayList<>();
        String query = "SELECT * FROM agenti";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String nume = resultSet.getString("nume");
                String parola = resultSet.getString("parola");
                agenti.add(new AgentDeVanzari(nume, parola));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la obținerea agenților din baza de date", e);
        }
        return agenti;
    }

    public AgentDeVanzari findByCredentials(String nume, String parola) {
        String query = "SELECT * FROM agenti WHERE nume = ? AND parola = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, nume);
            statement.setString(2, parola);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new AgentDeVanzari(resultSet.getString("nume"), resultSet.getString("parola"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea agentului în baza de date", e);
        }
        return null;
    }

    public AgentDeVanzari findByName(String nume) {
        String query = "SELECT * FROM agenti WHERE nume = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, nume);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new AgentDeVanzari(resultSet.getString("nume"), resultSet.getString("parola"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea agentului după nume", e);
        }
        return null;
    }

    public void deleteAgent(String nume) {
        String query = "DELETE FROM agenti WHERE nume = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, nume);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la ștergerea agentului din baza de date", e);
        }
    }

    private void initData() {
        List<AgentDeVanzari> agentiInitiali = new ArrayList<>();
        agentiInitiali.add(new AgentDeVanzari("agent1", "parola1"));
        agentiInitiali.add(new AgentDeVanzari("agent2", "parola2"));
        agentiInitiali.add(new AgentDeVanzari("agent3", "parola3"));
        agentiInitiali.add(new AgentDeVanzari("agent4", "parola4"));
        agentiInitiali.add(new AgentDeVanzari("agent5", "parola5"));
        for (AgentDeVanzari agent : agentiInitiali) {
            addAgent(agent);
        }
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
