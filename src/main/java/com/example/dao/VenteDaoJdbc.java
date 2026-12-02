
package com.example.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        if (quantite <= 0) {
            throw new ContrainteException("La quantité doit être positive", null);
        }

        String sqlProduit = "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE";
        String sqlStock = "UPDATE produit SET stock = stock - ? WHERE id = ?";
        String sqlVente = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

        try (Connection connexion = FabriqueConnexion.obtenirConnexion()) {

            connexion.setAutoCommit(false);

            try {
                BigDecimal prix;
                int stock;

                try (PreparedStatement ps = connexion.prepareStatement(sqlProduit)) {
                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ContrainteException("Produit introuvable", null);
                        }

                        prix = rs.getBigDecimal("prix");
                        stock = rs.getInt("stock");
                    }
                }

                if (stock < quantite) {
                    throw new ContrainteException("Stock insuffisant", null);
                }

                try (PreparedStatement ps = connexion.prepareStatement(sqlStock)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = connexion.prepareStatement(sqlVente)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }

                connexion.commit();

            } catch (Exception e) {
                connexion.rollback();

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new DonneesException("Erreur lors de la vente", e);
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur de connexion ou de transaction", e);
        }
    }
}
