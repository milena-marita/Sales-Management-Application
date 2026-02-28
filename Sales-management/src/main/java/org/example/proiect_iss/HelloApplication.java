package org.example.proiect_iss;

import domain.Produs;
import domain.Comanda;
import repository.AgentDBRepository;
import repository.ProdusDBRepository;
import repository.ComandaDBRepository;
import service.AgentService;
import service.ProdusService;
import service.ComandaService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.collections.FXCollections;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

import java.util.List;

public class HelloApplication extends Application {
    private AgentService agentService;
    private ProdusService produsService;
    private ComandaService comandaService;
    private Stage primaryStage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        try {
            agentService = new AgentService(new AgentDBRepository());
            produsService = new ProdusService(new ProdusDBRepository());
            comandaService = new ComandaService(new ComandaDBRepository());
        } catch (Exception e) {
            System.err.println("Eroare la inițializarea serviciilor: " + e.getMessage());
            return;
        }
        showLoginScene();
    }

    private void showLoginScene() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-border-color: black; -fx-border-width: 1px; -fx-background-color: #F2F2F2;");

        Label titleLabel = new Label("AGENȚI DE VÂNZĂRI");
        titleLabel.setFont(Font.font("Times New Roman", 36));
        titleLabel.setStyle("-fx-font-weight: bold;");

        Label subtitleLabel = new Label("Autentificare");
        subtitleLabel.setFont(Font.font("Times New Roman", 24));

        TextField emailField = new TextField();
        emailField.setPromptText("Nume");
        emailField.setMaxWidth(450);
        emailField.setMinWidth(400);
        emailField.setStyle("-fx-font-size: 16px; -fx-padding: 10px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Parola");
        passwordField.setMaxWidth(450);
        passwordField.setMinWidth(400);
        passwordField.setStyle("-fx-font-size: 16px; -fx-padding: 10px;");

        Button loginButton = new Button("Conectează-te");
        loginButton.setPrefWidth(300);
        loginButton.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-font-size: 16px; -fx-padding: 10px;");

        Label errorMessage = new Label();
        errorMessage.setTextFill(Color.RED);

        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();
            boolean isAuthenticated = agentService.autentificare(email, password);
            if (isAuthenticated) {
                showMainScene();
            } else {
                errorMessage.setText("Datele introduse sunt incorecte. Va rugam incercati din nou!");
            }
        });

        root.getChildren().addAll(titleLabel, subtitleLabel, emailField, passwordField, loginButton, errorMessage);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Aplicatie Agenti de Vanzari");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showMainScene() {
        BorderPane mainLayout = new BorderPane();

        VBox menuBox = new VBox(20);
        menuBox.setPadding(new Insets(20));
        menuBox.setStyle("-fx-background-color: #e0e0e0;");
        Label menuLabel = new Label("MENIU");
        menuLabel.setFont(Font.font("Times New Roman", 24));

        Button vizualizareProduseButton = new Button("Vizualizare produse");
        Button plaseazaComandaButton = new Button("Plasează o comandă");

        vizualizareProduseButton.setPrefWidth(200);
        plaseazaComandaButton.setPrefWidth(200);

        menuBox.getChildren().addAll(menuLabel, vizualizareProduseButton, plaseazaComandaButton);

        VBox centerBox = new VBox(10);
        centerBox.setPadding(new Insets(20));

        vizualizareProduseButton.setOnAction(e -> {
            centerBox.getChildren().clear();

            Label searchLabel = new Label("Căutare produs:");
            TextField searchField = new TextField();
            searchField.setPromptText("Introduceti numele produsului");

            TableView<Produs> tableView = new TableView<>();

            TableColumn<Produs, Integer> idColumn = new TableColumn<>("ID");
            idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            idColumn.setMinWidth(50);

            TableColumn<Produs, String> numeColumn = new TableColumn<>("Nume");
            numeColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
            numeColumn.setMinWidth(150);

            TableColumn<Produs, Double> pretColumn = new TableColumn<>("Preț");
            pretColumn.setCellValueFactory(new PropertyValueFactory<>("pret"));
            pretColumn.setMinWidth(100);

            TableColumn<Produs, Integer> cantitateColumn = new TableColumn<>("Cantitate");
            cantitateColumn.setCellValueFactory(new PropertyValueFactory<>("cantitate"));
            cantitateColumn.setMinWidth(100);

            tableView.getColumns().addAll(idColumn, numeColumn, pretColumn, cantitateColumn);
            tableView.setItems(FXCollections.observableArrayList(produsService.getProduseDisponibile()));

            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                List<Produs> produse = newVal.isEmpty()
                        ? produsService.getProduseDisponibile()
                        : produsService.searchProdusByName(newVal);
                tableView.setItems(FXCollections.observableArrayList(produse));
            });

            centerBox.getChildren().addAll(searchLabel, searchField, tableView);
        });

        plaseazaComandaButton.setOnAction(e -> {
            centerBox.getChildren().clear();
            Label errorMessage = new Label();
            errorMessage.setTextFill(Color.RED);

            TableView<Comanda> orderTable = new TableView<>();
            orderTable.setItems(FXCollections.observableArrayList(comandaService.getComenziPlasate()));

            TableColumn<Comanda, Integer> idCol = new TableColumn<>("ID Comandă");
            idCol.setCellValueFactory(new PropertyValueFactory<>("idComanda"));

            TableColumn<Comanda, String> produsCol = new TableColumn<>("Produs");
            produsCol.setCellValueFactory(cellData -> {
                Produs p = produsService.getProdusById(cellData.getValue().getIdProdus());
                return new SimpleStringProperty(p != null ? p.getNume() : "Necunoscut");
            });

            TableColumn<Comanda, Integer> cantCol = new TableColumn<>("Cantitate");
            cantCol.setCellValueFactory(new PropertyValueFactory<>("cantitate"));

            orderTable.getColumns().addAll(idCol, produsCol, cantCol);

            TextField idField = new TextField();
            idField.setPromptText("ID Produs");

            TextField cantitateField = new TextField();
            cantitateField.setPromptText("Cantitate");

            Button placeOrderButton = new Button("Plasează comanda");
            placeOrderButton.setStyle("-fx-background-color: black; -fx-text-fill: white;");

            placeOrderButton.setOnAction(orderEvent -> {
                try {
                    int productId = Integer.parseInt(idField.getText());
                    int quantity = Integer.parseInt(cantitateField.getText());

                    Produs produs = produsService.getProdusById(productId);
                    if (produs != null) {
                        if (produs.getCantitate() >= quantity) {
                            produsService.scadeStoc(produs, quantity);
                            comandaService.plaseazaComanda(new Comanda(productId, quantity));
                            orderTable.setItems(FXCollections.observableArrayList(comandaService.getComenziPlasate()));
                            errorMessage.setText("");
                        } else {
                            errorMessage.setText("Stoc insuficient pentru produsul selectat.");
                        }
                    } else {
                        errorMessage.setText("Produs inexistent.");
                    }
                } catch (NumberFormatException ex) {
                    errorMessage.setText("ID ul și cantitatea trebuie să fie numere.");
                }
            });

            HBox form = new HBox(10, idField, cantitateField, placeOrderButton);
            centerBox.getChildren().addAll(form, errorMessage, orderTable);
        });

        Button logoutButton = new Button("Log Out");
        logoutButton.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8px 16px;");
        logoutButton.setOnAction(e -> showLoginScene());

        mainLayout.setLeft(menuBox);
        mainLayout.setCenter(centerBox);
        mainLayout.setBottom(logoutButton);

        Scene scene = new Scene(mainLayout, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
