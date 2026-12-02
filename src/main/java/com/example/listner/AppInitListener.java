
package com.example.listner;

import com.example.dao.ProduitDao;
import com.example.dao.ProduitDaoJdbc;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        ProduitDao dao = new ProduitDaoJdbc();

        context.setAttribute("produitDAO", dao);
    }
}
