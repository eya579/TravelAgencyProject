package com.travel.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

public class ClientApp extends Application {

    // URL des services répartis
    private static final String SOAP_URL = "http://localhost:8080/ws";
    private static final String REST_URL = "http://localhost:8081/api/hotels";

    private HttpClient httpClient = HttpClient.newHttpClient();
    private ObjectMapper mapper = new ObjectMapper();
    private ListView<String> hotelList = new ListView<>();
    private TextArea consoleLog = new TextArea();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Agence de Voyage Distribuée (SOAP + REST)");

        // --- PARTIE GAUCHE : VOLS (SOAP) ---
        VBox flightBox = new VBox(10);
        flightBox.setStyle("-fx-border-color: black; -fx-padding: 10;");
        Label lblFlight = new Label("Recherche Vol (SOAP)");
        TextField destInput = new TextField();
        destInput.setPromptText("Destination (ex: Paris)");
        Button btnSearchFlight = new Button("Chercher Vol");
        Label lblFlightResult = new Label("Résultat...");

        btnSearchFlight.setOnAction(e -> searchFlightSOAP(destInput.getText(), lblFlightResult));

        flightBox.getChildren().addAll(lblFlight, destInput, btnSearchFlight, lblFlightResult);

        // --- PARTIE DROITE : HÔTELS (REST CRUD) ---
        VBox hotelBox = new VBox(10);
        hotelBox.setStyle("-fx-border-color: blue; -fx-padding: 10;");
        Label lblHotel = new Label("Gestion Hôtels (REST CRUD)");

        TextField hotelName = new TextField(); hotelName.setPromptText("Nom");
        TextField hotelCity = new TextField(); hotelCity.setPromptText("Ville");
        TextField hotelPrice = new TextField(); hotelPrice.setPromptText("Prix");

        Button btnAdd = new Button("Ajouter");
        Button btnRefresh = new Button("Rafraîchir Liste");
        Button btnDelete = new Button("Supprimer Sélection");

        btnAdd.setOnAction(e -> addHotelREST(hotelName.getText(), hotelCity.getText(), hotelPrice.getText()));
        btnRefresh.setOnAction(e -> refreshHotelsREST());
        btnDelete.setOnAction(e -> deleteHotelREST());

        hotelBox.getChildren().addAll(lblHotel, hotelName, hotelCity, hotelPrice, btnAdd, btnRefresh, btnDelete, hotelList);

        // --- LAYOUT GENERAL ---
        HBox mainLayout = new HBox(20, flightBox, hotelBox);
        mainLayout.setPadding(new Insets(15));

        // Console pour montrer "ce qui se passe" (Notifications techniques)
        consoleLog.setPrefHeight(100);
        VBox root = new VBox(10, mainLayout, new Label("Logs Système:"), consoleLog);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- LOGIQUE SOAP ---
    private void searchFlightSOAP(String destination, Label resultLabel) {
        try {
            // Construction manuelle de l'enveloppe SOAP (Le XML pur)
            String soapXml =
                    "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:soap=\"http://travel.com/soap\">" +
                            "<soapenv:Header/>" +
                            "<soapenv:Body>" +
                            "   <soap:getFlightRequest>" +
                            "       <soap:destination>" + destination + "</soap:destination>" +
                            "   </soap:getFlightRequest>" +
                            "</soapenv:Body>" +
                            "</soapenv:Envelope>";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SOAP_URL))
                    .header("Content-Type", "text/xml")
                    .POST(HttpRequest.BodyPublishers.ofString(soapXml))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Parsing simple du résultat (On cherche juste le texte pour l'affichage)
            String rawResponse = response.body();
            log("Réponse SOAP reçue: " + rawResponse); // Notification log

            if(rawResponse.contains("flightName")) {
                resultLabel.setText("Vol trouvé ! Voir logs.");
                showAlert("Succès", "Vol trouvé via SOAP !");
            }

        } catch (Exception ex) {
            log("Erreur SOAP: " + ex.getMessage());
        }
    }

    // --- LOGIQUE REST ---
    private void refreshHotelsREST() {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(REST_URL)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Désérialisation JSON -> List
            List<Map<String, Object>> hotels = mapper.readValue(response.body(), new TypeReference<>(){});
            ObservableList<String> items = FXCollections.observableArrayList();

            for(Map<String, Object> h : hotels) {
                items.add(h.get("id") + " - " + h.get("nom") + " (" + h.get("ville") + ")");
            }
            hotelList.setItems(items);
            log("REST: Liste hôtels mise à jour.");

        } catch (Exception e) { log("Erreur REST GET: " + e.getMessage()); }
    }

    private void addHotelREST(String nom, String ville, String prix) {
        try {
            // Création du JSON
            String json = String.format("{\"nom\":\"%s\", \"ville\":\"%s\", \"prix\":%s}", nom, ville, prix);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(REST_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            log("REST: Hôtel ajouté.");
            refreshHotelsREST();
            showAlert("Notification", "Hôtel ajouté avec succès !"); // Critère Notification

        } catch (Exception e) { log("Erreur REST POST: " + e.getMessage()); }
    }

    private void deleteHotelREST() {
        String selected = hotelList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String id = selected.split(" - ")[0]; // Extraction simple de l'ID
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(REST_URL + "/" + id))
                    .DELETE()
                    .build();
            httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            log("REST: Hôtel supprimé.");
            refreshHotelsREST();
        } catch (Exception e) { log("Erreur REST DELETE"); }
    }

    // Helpers
    private void log(String msg) { consoleLog.appendText(msg + "\n"); }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}