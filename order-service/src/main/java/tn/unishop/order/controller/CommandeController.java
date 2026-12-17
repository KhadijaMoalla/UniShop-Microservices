
package tn.unishop.order.controller;

import tn.unishop.order.model.Commande;
import tn.unishop.order.service.CommandeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    // GET : consulter toutes les commandes
    @GetMapping
    public ResponseEntity<List<Commande>> listerCommandes() {
        return ResponseEntity.ok(
                commandeService.listerCommandes()
        );
    }

    // GET : consulter une commande par ID
    @GetMapping("/{id}")
    public ResponseEntity<Commande> trouverCommande(
            @PathVariable int id) {

        return commandeService.trouverCommandeParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST : ajouter une commande
    @PostMapping
    public ResponseEntity<?> ajouterCommande(
            @RequestBody Commande commande) {

        try {
            Commande nouvelleCommande =
                    commandeService.ajouterCommande(commande);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(nouvelleCommande);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (HttpClientErrorException e) {

            return ResponseEntity
                    .status(e.getStatusCode())
                    .body("Erreur Product Service : "
                            + e.getResponseBodyAsString());

        } catch (RestClientException e) {

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Product Service est indisponible.");
        }
    }
}
