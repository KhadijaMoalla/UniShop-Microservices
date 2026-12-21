
package tn.unishop.order.service;

import tn.unishop.order.client.ProductClient;
import tn.unishop.order.client.ProductClient.ProduitInfo;
import tn.unishop.order.model.Commande;
import tn.unishop.order.repository.CommandeRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ProductClient productClient;

    public CommandeService(
            CommandeRepository commandeRepository,
            ProductClient productClient) {
        this.commandeRepository = commandeRepository;
        this.productClient = productClient;
    }

    public List<Commande> listerCommandes() {
        return commandeRepository.findAll();
    }

    public Optional<Commande> trouverCommandeParId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        return commandeRepository.findById(id);
    }

    public Commande ajouterCommande(Commande commande) {

        if (commande == null) {
            throw new IllegalArgumentException("La commande est obligatoire.");
        }

        if (commande.getNomClient() == null ||
                commande.getNomClient().isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }

        if (commande.getEmailClient() == null ||
                commande.getEmailClient().isBlank()) {
            throw new IllegalArgumentException("L'email du client est obligatoire.");
        }

        if (commande.getProduitId() == null || commande.getProduitId() <= 0) {
            throw new IllegalArgumentException("Identifiant du produit invalide.");
        }

        if (commande.getQuantite() == null || commande.getQuantite() <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        // Récupérer le produit depuis Product Service
        ProduitInfo produit = productClient.trouverProduit(commande.getProduitId());

        if (produit == null) {
            throw new IllegalArgumentException("Produit introuvable.");
        }

        if (produit.stock() == null
                || produit.stock() < commande.getQuantite()) {
            throw new IllegalArgumentException("Stock insuffisant.");
        }

        if (produit.prix() == null) {
            throw new IllegalArgumentException("Prix du produit indisponible.");
        }

        // Utiliser le vrai prix du Product Service
        BigDecimal prixReel = produit.prix();
        commande.setPrixUnitaire(prixReel);

        BigDecimal total = prixReel.multiply(
                BigDecimal.valueOf(commande.getQuantite())
        );

        commande.setMontantTotal(total);
        commande.setStatut("EN_ATTENTE");

        // Réserver le stock dans Product Service
        productClient.reserverStock(
                commande.getProduitId(),
                commande.getQuantite()
        );

        // Enregistrer la commande ; en cas d'échec, libérer le stock réservé
        try {
            return commandeRepository.save(commande);
        } catch (RuntimeException e) {
            try {
                productClient.libererStock(
                        commande.getProduitId(),
                        commande.getQuantite()
                );
            } catch (RuntimeException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
    }
}
