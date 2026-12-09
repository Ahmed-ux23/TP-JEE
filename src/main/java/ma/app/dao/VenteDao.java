package ma.app.dao;

import java.math.BigDecimal;

public interface VenteDao {
    void enregistrer(long produitId, int quantite, BigDecimal prixUnitaire);
    long compterPourProduit(long produitId);
}