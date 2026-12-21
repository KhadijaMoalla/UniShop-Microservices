
package tn.unishop.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(
            @Value("${product.service.url}") String productServiceUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(productServiceUrl)
                .build();
    }

    public ProduitInfo trouverProduit(int id) {

        return restClient.get()
                .uri("/api/produits/{id}", id)
                .retrieve()
                .body(ProduitInfo.class);
    }

    public void reserverStock(int id, int quantite) {

        restClient.post()
                .uri("/api/produits/{id}/reserver?quantite={quantite}",
                        id, quantite)
                .retrieve()
                .toBodilessEntity();
    }

    public void libererStock(int id, int quantite) {

        restClient.post()
                .uri("/api/produits/{id}/liberer?quantite={quantite}",
                        id, quantite)
                .retrieve()
                .toBodilessEntity();
    }

    public record ProduitInfo(
            Integer id,
            String nom,
            String description,
            BigDecimal prix,
            String categorie,
            Integer stock
    ) {}
}
