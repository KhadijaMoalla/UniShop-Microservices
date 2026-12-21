
package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.unishop.client.ProductApiClient;
import tn.unishop.model.Produit;

import java.io.IOException;

@WebServlet("/produit")
public class DetailProduitServlet extends HttpServlet {

    private final ProductApiClient productApiClient = new ProductApiClient();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            Produit produit = productApiClient.trouverProduitParId(id);

            if (produit == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Produit introuvable.");
                return;
            }

            request.setAttribute("produit", produit);

            request.getRequestDispatcher("/WEB-INF/views/detailProduit.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Appel au Gateway interrompu.", e);

        } catch (IOException e) {
            throw new ServletException("Impossible de contacter le Gateway.", e);
        }
    }
}
