
package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.client.ProductApiClient;

import java.io.IOException;

@WebServlet("/produits")
public class CatalogueServlet extends HttpServlet {

    private final ProductApiClient productApiClient =
            new ProductApiClient();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            request.setAttribute(
                    "produits",
                    productApiClient.listerProduits()
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/catalogue.jsp"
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
}
