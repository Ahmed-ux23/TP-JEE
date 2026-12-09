package ma.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public void enregistrer(long produitId, int quantite, BigDecimal prixUnitaire) {
        String sql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setLong(1, produitId);
            ps.setInt(2, quantite);
            ps.setBigDecimal(3, prixUnitaire);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
        }
    }

    @Override
    public long compterPourProduit(long produitId) {
        String sql = "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors du comptage des ventes", e);
        }
    }
}