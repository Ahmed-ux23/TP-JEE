package ma.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import ma.app.service.RegleMetierException;
import ma.app.service.VenteService;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    @EJB
    private VenteService venteService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            long produitId = Long.parseLong(request.getParameter("produitId"));
            int quantite = Integer.parseInt(request.getParameter("quantite"));
            venteService.vendre(produitId, quantite);
            request.getSession().setAttribute("flash", "Vente directe enregistrée avec succès.");
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("flashError", "Quantité invalide.");
        } catch (RegleMetierException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/produits");
    }
}