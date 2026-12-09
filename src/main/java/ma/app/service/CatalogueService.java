package ma.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import ma.app.dao.ProduitDao;
import ma.app.dao.VenteDao;
import ma.app.model.Produit;

@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    public Produit enregistrer(Produit produit) {
        if (produit.getNom() == null || produit.getNom().isBlank()) {
            throw new RegleMetierException("Le nom du produit est obligatoire.");
        }
        if (produit.getPrix() == null || produit.getPrix().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegleMetierException("Le prix doit être strictement positif.");
        }
        if (produit.getStock() < 0) {
            throw new RegleMetierException("Le stock ne peut pas être négatif.");
        }
        if (produit.getId() == null) {
            return produitDao.creer(produit);
        } else {
            produitDao.modifier(produit);
            return produit;
        }
    }

    public void supprimer(long id) {
        if (venteDao.compterPourProduit(id) > 0) {
            throw new RegleMetierException("Impossible de supprimer ce produit : il a déjà été vendu.");
        }
        produitDao.supprimer(id);
    }
}