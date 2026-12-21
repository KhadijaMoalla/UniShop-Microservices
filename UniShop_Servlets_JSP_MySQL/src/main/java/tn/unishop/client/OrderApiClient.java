
package tn.unishop.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class OrderApiClient {

    private static final String GATEWAY_URL =
            resoudreUrlGateway() + "/api/commandes";

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    private static String resoudreUrlGateway() {
        String url = System.getProperty("unishop.gateway.url");
        if (url == null || url.isBlank()) {
            url = System.getenv("UNISHOP_GATEWAY_URL");
        }
        if (url == null || url.isBlank()) {
            url = "http://localhost:8086";
        }
        return url.endsWith("/")
                ? url.substring(0, url.length() - 1)
                : url;
    }

    public Map<String, Object> creerCommande(
            String nom,
            String email,
            int produitId,
            int quantite,
            BigDecimal prixUnitaire
    ) throws IOException, InterruptedException {

        Map<String, Object> commande = new HashMap<>();
        commande.put("nomClient", nom);
        commande.put("emailClient", email);
        commande.put("produitId", produitId);
        commande.put("quantite", quantite);
        commande.put("prixUnitaire", prixUnitaire);

        String json = objectMapper.writeValueAsString(commande);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GATEWAY_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 201) {
            throw new IOException(
                    "Erreur lors de la création de la commande : HTTP "
                            + response.statusCode() + " - "
                            + response.body()
            );
        }

        return objectMapper.readValue(
                response.body(),
                new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {}
        );
    }
}
