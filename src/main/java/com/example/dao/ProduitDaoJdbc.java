
package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.model.Produit;

public class ProduitDaoJdbc implements ProduitDao {

    @Override
    public List<Produit> trouverTous() {
        return rechercher("", "nom");
    }


@Override
public List<Produit> rechercher(String motCle, String tri) {
    List<Produit> produits = new ArrayList<>();

    if (tri == null) {
        tri = "nom";
    }

    String colonne = switch (tri) {
        case "prix" -> "prix ASC";
        case "prix_desc" -> "prix DESC";
        case "stock" -> "stock ASC";
        default -> "nom ASC";
    };

    String sql = "SELECT id, nom, description, prix, stock FROM produit "
               + "WHERE nom LIKE ? OR description LIKE ? "
               + "ORDER BY " + colonne;

    try (Connection connexion = FabriqueConnexion.obtenirConnexion();
         PreparedStatement ps = connexion.prepareStatement(sql)) {

        String recherche = "%" + (motCle == null ? "" : motCle) + "%";

        ps.setString(1, recherche);
        ps.setString(2, recherche);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                produits.add(lireProduit(rs));
            }
        }

        return produits;

    } catch (SQLException e) {
        throw new DonneesException("Erreur lors de la recherche des produits", e);
    }
}

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT id, nom, description, prix, stock FROM produit WHERE id = ?";

        try (Connection connexion = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(lireProduit(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche du produit", e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";

        try (Connection connexion = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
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

        try (Connection connexion = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit", e);
        }
    }


@Override
public void supprimer(long id) {
    String sql = "DELETE FROM produit WHERE id = ?";

    try (Connection connexion = FabriqueConnexion.obtenirConnexion();
         PreparedStatement ps = connexion.prepareStatement(sql)) {

        ps.setLong(1, id);
        ps.executeUpdate();

    } catch (SQLException e) {

        if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
            throw new ContrainteException(
                "Impossible de supprimer ce produit : il possède des ventes.",
                e
            );
        }

        throw new DonneesException(
            "Erreur lors de la suppression du produit",
            e
        );
    }
}


    private Produit lireProduit(ResultSet rs) throws SQLException {
        Produit produit = new Produit();
        produit.setId(rs.getLong("id"));
        produit.setNom(rs.getString("nom"));
        produit.setDescription(rs.getString("description"));
        produit.setPrix(rs.getBigDecimal("prix"));
        produit.setStock(rs.getInt("stock"));
        return produit;
    }
}
