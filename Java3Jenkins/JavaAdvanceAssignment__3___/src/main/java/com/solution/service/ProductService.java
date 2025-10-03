package com.solution.service;

import com.solution.dao.ProductDAO;
import com.solution.model.Product;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();

    public List<Product> getAllProducts() {
        return productDAO.getAll();
    }

    public boolean saveProduct(String title, int quantity, String size, Part imagePart, ServletContext context) throws IOException {
        String imagePath = null;

        if (imagePart != null && imagePart.getSize() > 0) {
            imagePath = saveImage(imagePart, context);
        }

        Product product = new Product(title, quantity, size, imagePath);
        productDAO.save(product);
        return true;
    }

    public boolean updateProduct(int id, String title, int quantity, String size, Part imagePart, ServletContext context) throws IOException {
        Product existingProduct = productDAO.getById(id);
        if (existingProduct == null) return false;

        existingProduct.setTitle(title);
        existingProduct.setQuantity(quantity);
        existingProduct.setSize(size);

        if (imagePart != null && imagePart.getSize() > 0) {
            if (existingProduct.getImagePath() != null) {
                deleteImage(existingProduct.getImagePath(), context);
            }
            String newImagePath = saveImage(imagePart, context);
            existingProduct.setImagePath(newImagePath);
        }

        productDAO.update(existingProduct);
        return true;
    }

    public boolean deleteProduct(int id, ServletContext context) {
        Product product = productDAO.getById(id);
        if (product == null) return false;

        if (product.getImagePath() != null) {
            deleteImage(product.getImagePath(), context);
        }

        productDAO.delete(product);
        return true;
    }

    public long getTotalImageSize() {
        List<Product> products = productDAO.getAll();
        long totalSizeBytes = 0;
        for (Product product : products) {
            if (product.getImagePath() != null) {
                File file = new File(product.getImagePath());
                if (file.exists()) {
                    totalSizeBytes += file.length();
                }
            }
        }
        return totalSizeBytes / (1024 * 1024); // bytes to MB
    }

    private String saveImage(Part imagePart, ServletContext context) throws IOException {
        String uploadsDir = context.getRealPath("/uploads");
        File uploadsFolder = new File(uploadsDir);
        if (!uploadsFolder.exists()) {
            uploadsFolder.mkdirs();
        }

        String fileName = System.currentTimeMillis() + "_" + imagePart.getSubmittedFileName();
        String filePath = uploadsDir + File.separator + fileName;
        imagePart.write(filePath);

        return "uploads/" + fileName;
    }

    private void deleteImage(String relativeImagePath, ServletContext context) {
        String fullPath = context.getRealPath("/") + File.separator + relativeImagePath.replace("/", File.separator);
//        String fullPath = context.getRealPath("/") + relativeImagePath;
        File file = new File(fullPath);
        if (file.exists()) {
            file.delete();
        }
    }
}
