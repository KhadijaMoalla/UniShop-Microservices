
package tn.unishop.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import tn.unishop.model.Produit;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ProductApiClient {

    private static final String GATEWAY_URL =
            "http://localhost:8086/api/produits";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ProductApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<Produit> listerProduits() throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GATEWAY_URL))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException("Erreur Gateway : HTTP "
                    + response.statusCode());
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<Produit>>() {}
        );
    }

    public Produit trouverProduitParId(int id)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GATEWAY_URL + "/" + id))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 404) {
            return null;
        }

        if (response.statusCode() != 200) {
            throw new IOException("Erreur Gateway : HTTP "
                    + response.statusCode());
        }

        return objectMapper.readValue(
                response.body(),
                Produit.class
        );
    }
}
