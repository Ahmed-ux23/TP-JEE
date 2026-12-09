package ma.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ma.app.model.Produit;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, "nom");
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String colonneTri = switch (tri == null ? "nom" : tri) {
            case "prix" -> "prix ASC";
            case "prix_desc" -> "prix DESC";
            case "stock" -> "stock DESC";
            default -> "nom ASC";
        };

        boolean aFiltre = (motCle != null && !motCle.isBlank());
        String sql = "SELECT id, nom, description, prix, stock FROM produit"
                + (aFiltre ? " WHERE LOWER(nom) LIKE ? OR LOWER(description) LIKE ?" : "")
                + " ORDER BY " + colonneTri;

        List<Produit> resultats = new ArrayList<>();
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            if (aFiltre) {
                String motif = "%" + motCle.trim().toLowerCase() + "%";
                ps.setString(1, motif);
                ps.setString(2, motif);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(hydrater(rs));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits", e);
        }
        return resultats;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT id, nom, description, prix, stock FROM produit WHERE id = ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(hydrater(rs));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche du produit id=" + id, e);
        }
        return Optional.empty();
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    produit.setId(keys.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Produit introuvable : id=" + produit.getId());
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit id=" + produit.getId(), e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la suppression du produit id=" + id, e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la mise à jour du stock", e);
        }
    }

    private Produit hydrater(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock")
        );
    }
}