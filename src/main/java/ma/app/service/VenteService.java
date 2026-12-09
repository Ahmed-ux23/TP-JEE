package ma.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.app.dao.ProduitDao;
import ma.app.dao.VenteDao;
import ma.app.model.Produit;

@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité vendue doit être supérieure à 0.");
        }
        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable : id=" + produitId));

        boolean stockOk = produitDao.diminuerStock(produitId, quantite);
        if (!stockOk) {
            throw new StockInsuffisantException("Stock insuffisant pour « " + produit.getNom() + " » (disponible : " + produit.getStock() + ").");
        }
        venteDao.enregistrer(produitId, quantite, produit.getPrix());
    }
}