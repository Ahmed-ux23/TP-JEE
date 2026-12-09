package ma.app.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import ma.app.model.LignePanier;
import ma.app.model.Produit;

@Stateful
@StatefulTimeout(value = 20, unit = TimeUnit.MINUTES)
public class PanierService implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<Long, LignePanier> lignes = new LinkedHashMap<>();

    @EJB
    private CatalogueService catalogueService;

    @EJB
    private VenteService venteService;

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité ajoutée doit être strictement positive.");
        }
        Produit produit = catalogueService.trouver(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable : id=" + produitId));

        LignePanier existante = lignes.get(produitId);
        if (existante != null) {
            existante.setQuantite(existante.getQuantite() + quantite);
        } else {
            lignes.put(produitId, new LignePanier(produit, quantite));
        }
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes.values());
    }

    public BigDecimal getTotal() {
        return lignes.values().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Remove(retainIfException = true)
    public void commander() {
        if (lignes.isEmpty()) {
            throw new RegleMetierException("Le panier est vide.");
        }
        for (LignePanier ligne : lignes.values()) {
            venteService.vendre(ligne.getProduit().getId(), ligne.getQuantite());
        }
        lignes.clear();
    }
}