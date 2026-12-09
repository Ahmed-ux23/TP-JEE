package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import ma.app.service.PanierService;
import ma.app.service.RegleMetierException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private PanierService getPanier(HttpSession session) throws ServletException {
        PanierService panier = (PanierService) session.getAttribute("panier");
        if (panier == null) {
            try {
                panier = (PanierService) new InitialContext().lookup("java:module/PanierService");
                session.setAttribute("panier", panier);
            } catch (NamingException e) {
                throw new ServletException("Impossible d'initialiser le panier EJB", e);
            }
        }
        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PanierService panier = getPanier(request.getSession());
        request.setAttribute("lignes", panier.getLignes());
        request.setAttribute("total", panier.getTotal());
        request.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        PanierService panier = getPanier(session);
        String action = request.getParameter("action");
        try {
            if ("ajouter".equals(action)) {
                long produitId = Long.parseLong(request.getParameter("produitId"));
                int quantite = Integer.parseInt(request.getParameter("quantite"));
                panier.ajouter(produitId, quantite);
                session.setAttribute("flash", "Produit ajouté au panier.");
                response.sendRedirect(request.getContextPath() + "/produits");
                return;
            } else if ("retirer".equals(action)) {
                long produitId = Long.parseLong(request.getParameter("produitId"));
                panier.retirer(produitId);
                session.setAttribute("flash", "Article retiré du panier.");
            } else if ("commander".equals(action)) {
                panier.commander();
                session.removeAttribute("panier");
                session.setAttribute("flash", "Commande validée avec succès !");
                response.sendRedirect(request.getContextPath() + "/produits");
                return;
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Quantité invalide.");
        } catch (RegleMetierException e) {
            session.setAttribute("flashError", e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/panier");
    }
}