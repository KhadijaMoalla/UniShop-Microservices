
package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.client.ProductApiClient;
import tn.unishop.client.OrderApiClient;
import tn.unishop.model.Produit;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

@WebServlet("/commande")
public class CommandeServlet extends HttpServlet {

    private final ProductApiClient productApiClient =
            new ProductApiClient();

    private final OrderApiClient orderApiClient =
            new OrderApiClient();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            Produit produit =
                    productApiClient.trouverProduitParId(id);

            if (produit == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Produit introuvable."
                );
                return;
            }

            request.setAttribute("produit", produit);

            request.getRequestDispatcher(
                    "/WEB-INF/views/commande.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(
                    "Appel au Gateway interrompu.", e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String nom = request.getParameter("nom");
        String email = request.getParameter("email");

        try {
            int produitId = Integer.parseInt(
                    request.getParameter("produitId")
            );

            int quantite = Integer.parseInt(
                    request.getParameter("quantite")
            );

            if (nom == null || nom.isBlank()
                    || email == null
                    || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                    || quantite <= 0) {

                afficherErreur(request, response,
                        produitId,
                        "Veuillez saisir des informations valides.");
                return;
            }

            Produit produit =
                    productApiClient.trouverProduitParId(produitId);

            if (produit == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Produit introuvable."
                );
                return;
            }

            if (quantite > produit.getStock()) {
                afficherErreur(request, response, produitId,
                        "Stock insuffisant.");
                return;
            }

            Map<String, Object> resultat =
                    orderApiClient.creerCommande(
                            nom.trim(),
                            email.trim(),
                            produitId,
                            quantite,
                            produit.getPrix()
                    );

            request.setAttribute("commandeId", resultat.get("id"));
            request.setAttribute("nomClient", nom.trim());

            request.getRequestDispatcher(
                    "/WEB-INF/views/confirmation.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant ou quantité invalide."
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(
                    "Appel au Gateway interrompu.", e
            );
        } catch (IOException | IllegalArgumentException e) {
            afficherErreur(
                    request, response,
                    lireProduitId(request),
                    "Impossible de traiter la commande : " + e.getMessage()
            );
        }
    }

    private void afficherErreur(
            HttpServletRequest request,
            HttpServletResponse response,
            int produitId,
            String message
    ) throws ServletException, IOException {

        request.setAttribute("erreur", message);

        try {
            request.setAttribute(
                    "produit",
                    productApiClient.trouverProduitParId(produitId)
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(e);
        } catch (IOException e) {
            log("Impossible de recharger le produit depuis le Gateway.", e);
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/commande.jsp"
        ).forward(request, response);
    }

    private int lireProduitId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("produitId"));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
