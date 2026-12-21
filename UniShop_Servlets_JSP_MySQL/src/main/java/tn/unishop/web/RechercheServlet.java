package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.client.ProductApiClient;
import tn.unishop.model.Produit;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {

    private final ProductApiClient productApiClient = new ProductApiClient();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String q = request.getParameter("q");
        String terme = (q == null) ? "" : q.trim();

        try {
            List<Produit> produits = productApiClient.listerProduits();

            if (!terme.isBlank()) {
                String recherche = terme.toLowerCase(Locale.ROOT);
                produits = produits.stream()
                        .filter(p -> contient(p.getNom(), recherche)
                                || contient(p.getCategorie(), recherche))
                        .toList();
            }

            request.setAttribute("terme", terme);
            request.setAttribute("produits", produits);

            request.getRequestDispatcher(
                    "/WEB-INF/views/recherche.jsp"
            ).forward(request, response);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(
                    "Appel au Gateway interrompu.", e
            );
        } catch (IOException e) {
            throw new ServletException(
                    "Impossible de contacter le Gateway.", e
            );
        }
    }

    private boolean contient(String valeur, String recherche) {
        return valeur != null
                && valeur.toLowerCase(Locale.ROOT).contains(recherche);
    }
}
