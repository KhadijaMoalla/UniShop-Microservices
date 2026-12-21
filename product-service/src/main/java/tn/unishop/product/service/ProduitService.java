
package tn.unishop.product.service;

import tn.unishop.product.model.Produit;
import tn.unishop.product.repository.ProduitRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;

    public ProduitService(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    // Consulter tous les produits
    public List<Produit> listerProduits() {
        return produitRepository.findAll();
    }

    // Consulter un produit par ID
    public Optional<Produit> trouverProduitParId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        return produitRepository.findById(id);
    }

    // Ajouter un produit
    public Produit ajouterProduit(Produit produit) {
        verifierProduit(produit);
        return produitRepository.save(produit);
    }

    // Modifier un produit
    public boolean modifierProduit(int id, Produit produit) {
        verifierProduit(produit);

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        produit.setId(id);
        return produitRepository.update(produit);
    }

    // Supprimer un produit
    public boolean supprimerProduit(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        return produitRepository.delete(id);
    }

    // Vérifier les données
    private void verifierProduit(Produit produit) {
        if (produit == null) {
            throw new IllegalArgumentException(
                    "Le produit est obligatoire."
            );
        }

        if (produit.getNom() == null ||
                produit.getNom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire."
            );
        }

        if (produit.getCategorie() == null ||
                produit.getCategorie().isBlank()) {
            throw new IllegalArgumentException(
                    "La catégorie est obligatoire."
            );
        }

        if (produit.getPrix() == null ||
                produit.getPrix().signum() < 0) {
            throw new IllegalArgumentException(
                    "Le prix doit être positif ou égal à zéro."
            );
        }

        if (produit.getStock() < 0) {
            throw new IllegalArgumentException(
                    "Le stock doit être positif ou égal à zéro."
            );
        }
    }

    // Réserver une quantité de stock
    public boolean reserverStock(int id, int quantite) {

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        return produitRepository.reserverStock(id, quantite);
    }

    // Libérer une quantité de stock (annulation d'une réservation)
    public boolean libererStock(int id, int quantite) {

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        return produitRepository.libererStock(id, quantite);
    }

}
