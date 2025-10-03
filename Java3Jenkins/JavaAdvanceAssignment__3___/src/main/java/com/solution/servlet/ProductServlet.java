package com.solution.servlet;

import com.solution.model.Product;
import com.solution.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/products")
@MultipartConfig(
        fileSizeThreshold = 1024 * 512,
        maxFileSize = 1024 * 1024 * 5,
        maxRequestSize = 1024 * 1024 * 10
)
public class ProductServlet extends HttpServlet {

    private final ProductService productService = new ProductService();

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("user") != null;
    }

    // Utility method to parse URL-encoded form data from request body
    private Map<String, String> parseFormData(HttpServletRequest req) throws IOException {
        Map<String, String> formData = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String[] pairs = sb.toString().split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx > 0 && idx < pair.length() - 1) {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name());
                String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name());
                formData.put(key, value);
            }
        }
        return formData;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect("login");
            return;
        }

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            handleDelete(req, resp);
            return;
        }

        List<Product> products = productService.getAllProducts();
        req.setAttribute("products", products);
        req.getRequestDispatcher("products.jsp").forward(req, resp);
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        String message = null;
        String errorMessage = null;

        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                boolean deleted = productService.deleteProduct(id, getServletContext());
                if (deleted) {
                    message = "Product deleted successfully";
                } else {
                    errorMessage = "Product not found or could not be deleted";
                }
            } catch (Exception e) {
                errorMessage = "Error deleting product: " + e.getMessage();
                e.printStackTrace();
            }
        } else {
            errorMessage = "Product ID is missing";
        }

        List<Product> products = productService.getAllProducts();
        req.setAttribute("products", products);
        if (message != null) req.setAttribute("message", message);
        if (errorMessage != null) req.setAttribute("errorMessage", errorMessage);

        req.getRequestDispatcher("products.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect("login");
            return;
        }

        String action = req.getParameter("action");
        String message = null;
        String errorMessage = null;

        try {
            String title = req.getParameter("title");
            int quantity = Integer.parseInt(req.getParameter("quantity"));
            String size = req.getParameter("size");
            Part imagePart = req.getPart("image");

            if ("update".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                boolean updated = productService.updateProduct(id, title, quantity, size, imagePart, getServletContext());
                if (updated) {
                    message = "Product updated successfully";
                } else {
                    errorMessage = "Failed to update product";
                }
            } else {
                // Default: add new product
                boolean saved = productService.saveProduct(title, quantity, size, imagePart, getServletContext());
                if (saved) {
                    message = "Product added successfully";
                } else {
                    errorMessage = "Failed to add product";
                }
            }
        } catch (Exception e) {
            errorMessage = "Error: " + e.getMessage();
            e.printStackTrace();
        }

        List<Product> products = productService.getAllProducts();
        req.setAttribute("products", products);

        if (message != null) req.setAttribute("message", message);
        if (errorMessage != null) req.setAttribute("errorMessage", errorMessage);

        req.getRequestDispatcher("products.jsp").forward(req, resp);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("Unauthorized");
            return;
        }

        Map<String, String> formData = parseFormData(req);

        String message;
        String errorMessage = null;

        try {
            int id = Integer.parseInt(formData.get("id"));
            String title = formData.get("title");
            int quantity = Integer.parseInt(formData.get("quantity"));
            String size = formData.get("size");
            // Image upload via PUT is complicated; typically handled by POST/multipart form. We'll skip image update here.

            boolean updated = productService.updateProduct(id, title, quantity, size, null, getServletContext());
            if (updated) {
                message = "Product updated successfully";
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(message);
            } else {
                errorMessage = "Failed to update product";
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(errorMessage);
            }
        } catch (Exception e) {
            errorMessage = "Error: " + e.getMessage();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(errorMessage);
            e.printStackTrace();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("Unauthorized");
            return;
        }

        Map<String, String> formData = parseFormData(req);

        String message;
        String errorMessage = null;

        try {
            int id = Integer.parseInt(formData.get("id"));
            boolean deleted = productService.deleteProduct(id, getServletContext());
            if (deleted) {
                message = "Product deleted successfully";
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(message);
            } else {
                errorMessage = "Product not found or could not be deleted";
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(errorMessage);
            }
        } catch (Exception e) {
            errorMessage = "Error deleting product: " + e.getMessage();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(errorMessage);
            e.printStackTrace();
        }
    }
}
