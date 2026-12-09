package ma.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import ma.app.model.Produit;
import ma.app.service.CatalogueService;
import ma.app.service.RegleMetierException;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    @EJB
    private CatalogueService catalogueService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("new".equals(action)) {
            request.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(request, response);
            return;
        }
        if ("edit".equals(action)) {
            long id = Long.parseLong(request.getParameter("id"));
            Optional<Produit> prod = catalogueService.trouver(id);
            if (prod.isPresent()) {
                request.setAttribute("produit", prod.get());
                request.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/produits");
            }
            return;
        }
        String motCle = request.getParameter("q");
        String tri = request.getParameter("tri");
        List<Produit> produits = catalogueService.lister(motCle, tri);
        request.setAttribute("produits", produits);
        request.setAttribute("q", motCle);
        request.setAttribute("tri", (tri == null || tri.isBlank()) ? "nom" : tri);
        request.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));
                catalogueService.supprimer(id);
                request.getSession().setAttribute("flash", "Produit supprimé avec succès.");
                response.sendRedirect(request.getContextPath() + "/produits");
                return;
            }
            String idStr = request.getParameter("id");
            String nom = request.getParameter("nom");
            String description = request.getParameter("description");
            String prixStr = request.getParameter("prix");
            String stockStr = request.getParameter("stock");
            if (prixStr == null || prixStr.isBlank()) {
                throw new RegleMetierException("Le prix est obligatoire.");
            }
            BigDecimal prix = new BigDecimal(prixStr);
            int stock = (stockStr == null || stockStr.isBlank()) ? 0 : Integer.parseInt(stockStr);
            if (idStr == null || idStr.isBlank() || "0".equals(idStr)) {
                catalogueService.enregistrer(new Produit(null, nom, description, prix, stock));
                request.getSession().setAttribute("flash", "Produit ajouté avec succès.");
            } else {
                Long id = Long.parseLong(idStr);
                catalogueService.enregistrer(new Produit(id, nom, description, prix, stock));
                request.getSession().setAttribute("flash", "Produit modifié avec succès.");
            }
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("flashError", "Format numérique invalide pour le prix ou le stock.");
        } catch (RegleMetierException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/produits");
    }
}