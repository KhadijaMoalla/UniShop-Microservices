
package tn.unishop.customer.controller;

import tn.unishop.customer.model.Client;
import tn.unishop.customer.service.ClientService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // GET : consulter tous les clients
    @GetMapping
    public ResponseEntity<List<Client>> listerClients() {
        return ResponseEntity.ok(
                clientService.listerClients()
        );
    }

    // GET : consulter un client par ID
    @GetMapping("/{id}")
    public ResponseEntity<Client> trouverClient(@PathVariable int id) {
        return clientService.trouverClientParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST : ajouter un client
    @PostMapping
    public ResponseEntity<Client> ajouterClient(
            @RequestBody Client client) {

        Client nouveauClient = clientService.ajouterClient(client);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nouveauClient);
    }

    // PUT : modifier un client
    @PutMapping("/{id}")
    public ResponseEntity<String> modifierClient(
            @PathVariable int id,
            @RequestBody Client client) {

        boolean modifie = clientService.modifierClient(id, client);

        if (modifie) {
            return ResponseEntity.ok("Client modifié avec succès.");
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE : supprimer un client
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerClient(@PathVariable int id) {

        boolean supprime = clientService.supprimerClient(id);

        if (supprime) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
