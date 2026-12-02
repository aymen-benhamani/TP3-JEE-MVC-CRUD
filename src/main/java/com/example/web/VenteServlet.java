
package com.example.web;

import java.io.IOException;

import com.example.dao.VenteDao;
import com.example.dao.VenteDaoJdbc;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() throws ServletException {
        venteDao = new VenteDaoJdbc();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        try {
            long produitId = Long.parseLong(request.getParameter("produitId"));
            int quantite = Integer.parseInt(request.getParameter("quantite"));

            venteDao.vendre(produitId, quantite);

            session.setAttribute("flashSucces", "Vente réalisée avec succès.");

        } catch (NumberFormatException e) {
            session.setAttribute("flashErreur", "Identifiant ou quantité invalide.");

        } catch (RuntimeException e) {
            session.setAttribute("flashErreur", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/produits");
    }
}
