
package tn.unishop.product.controller;

import tn.unishop.product.model.Produit;
import tn.unishop.product.service.ProduitService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    // GET : consulter tous les produits
    @GetMapping
    public ResponseEntity<List<Produit>> listerProduits() {
        return ResponseEntity.ok(
                produitService.listerProduits()
        );
    }

    // GET : consulter un produit par ID
    @GetMapping("/{id}")
    public ResponseEntity<Produit> trouverProduit(@PathVariable int id) {
        return produitService.trouverProduitParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST : ajouter un produit
    @PostMapping
    public ResponseEntity<Produit> ajouterProduit(
            @RequestBody Produit produit) {

        Produit nouveauProduit =
                produitService.ajouterProduit(produit);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nouveauProduit);
    }

    // PUT : modifier un produit
    @PutMapping("/{id}")
    public ResponseEntity<String> modifierProduit(
            @PathVariable int id,
            @RequestBody Produit produit) {

        boolean modifie = produitService.modifierProduit(id, produit);

        if (modifie) {
            return ResponseEntity.ok("Produit modifié avec succès.");
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE : supprimer un produit
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerProduit(
            @PathVariable int id) {

        boolean supprime =
                produitService.supprimerProduit(id);

        if (supprime) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // POST : réserver une quantité de stock
    @PostMapping("/{id}/reserver")
    public ResponseEntity<String> reserverStock(
            @PathVariable int id,
            @RequestParam int quantite) {

        boolean reserve = produitService.reserverStock(id, quantite);

        if (reserve) {
            return ResponseEntity.ok("Stock mis à jour avec succès.");
        }

        return ResponseEntity.badRequest()
                .body("Stock insuffisant ou produit introuvable.");
    }

    // POST : libérer une quantité de stock
    @PostMapping("/{id}/liberer")
    public ResponseEntity<String> libererStock(
            @PathVariable int id,
            @RequestParam int quantite) {

        boolean libere = produitService.libererStock(id, quantite);

        if (libere) {
            return ResponseEntity.ok("Stock libéré avec succès.");
        }

        return ResponseEntity.notFound().build();
    }

}
