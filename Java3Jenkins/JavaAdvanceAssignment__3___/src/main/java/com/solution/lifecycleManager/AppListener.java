package com.solution.lifecycleManager;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Web application started.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Shutdown MySQL abandoned connection cleanup thread
        try {
            AbandonedConnectionCleanupThread.checkedShutdown();
            System.out.println("MySQL cleanup thread shutdown successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Web application stopped.");
    }
}
