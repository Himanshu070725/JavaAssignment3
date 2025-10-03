<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.solution.model.Product" %>

<%
    List<Product> products = (List<Product>) request.getAttribute("products");
    String message = (String) request.getAttribute("message");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>

<!DOCTYPE html>
<html>
<head>
    <title>Products</title>
    <!-- Bootstrap CSS CDN -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <script>
        async function deleteProduct(id) {
            if (!confirm("Are you sure you want to delete this product?")) return;

            try {
                const response = await fetch('<%=request.getContextPath()%>/products', {
                    method: 'DELETE',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded'
                    },
                    body: 'id=' + encodeURIComponent(id)
                });
                const text = await response.text();
                alert(text);
                if (response.ok) {
                    location.reload();
                }
            } catch (e) {
                alert('Error deleting product: ' + e.message);
            }
        }

        function loadProductForUpdate(id, title, quantity, size) {
            document.getElementById('action').value = 'update';
            document.getElementById('id').value = id;
            document.getElementById('title').value = title;
            document.getElementById('quantity').value = quantity;
            document.getElementById('size').value = size;
            // Note: Image cannot be pre-filled for security reasons
            window.scrollTo(0, 0);
        }

        function resetForm() {
            document.getElementById('action').value = 'add';
            document.getElementById('id').value = '';
            document.getElementById('title').value = '';
            document.getElementById('quantity').value = '';
            document.getElementById('size').value = '';
            document.getElementById('image').value = '';
        }
    </script>
</head>
<body>
<div class="container my-5">

    <!-- Logout Button -->
    <div class="d-flex justify-content-end mb-3">
        <a href="<%=request.getContextPath()%>/logout" class="btn btn-outline-danger">Logout</a>
    </div>

    <h1 class="mb-4">Product Management</h1>

    <% if (message != null) { %>
        <div class="alert alert-success"><%= message %></div>
    <% } %>
    <% if (errorMessage != null) { %>
        <div class="alert alert-danger"><%= errorMessage %></div>
    <% } %>

    <!-- Add / Update Form -->
    <form method="post" action="products" enctype="multipart/form-data" class="mb-5">
        <input type="hidden" name="action" id="action" value="add">
        <input type="hidden" name="id" id="id">

        <div class="mb-3">
            <label for="title" class="form-label">Title:</label>
            <input type="text" name="title" id="title" class="form-control" required>
        </div>

        <div class="mb-3">
            <label for="quantity" class="form-label">Quantity:</label>
            <input type="number" name="quantity" id="quantity" class="form-control" required min="0">
        </div>

        <div class="mb-3">
            <label for="size" class="form-label">Size:</label>
            <select name="size" id="size" class="form-select" required>
                <option value="">Select size</option>
                <option value="S">S</option>
                <option value="M">M</option>
                <option value="L">L</option>
                <option value="XL">XL</option>
            </select>
        </div>

        <div class="mb-3">
            <label for="image" class="form-label">Image:</label>
            <input type="file" name="image" id="image" class="form-control" accept="image/*">
        </div>

        <button type="submit" class="btn btn-primary me-2">Save Product</button>
        <button type="button" class="btn btn-secondary" onclick="resetForm()">Reset Form</button>
    </form>

    <hr>

    <!-- Product List -->
    <div class="table-responsive">
        <table class="table table-bordered align-middle">
            <thead class="table-light">
            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Quantity</th>
                <th>Size</th>
                <th>Image</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <% if (products != null) {
                for (Product p : products) { %>
                    <tr>
                        <td><%= p.getId() %></td>
                        <td><%= p.getTitle() %></td>
                        <td><%= p.getQuantity() %></td>
                        <td><%= p.getSize() %></td>
                        <td>
                            <% if (p.getImagePath() != null && !p.getImagePath().isEmpty()) { %>
                                <img src="<%=request.getContextPath() + "/" + p.getImagePath()%>" alt="Image" width="50" class="img-thumbnail" />
                            <% } else { %>
                                <span class="text-muted">No Image</span>
                            <% } %>
                        </td>
                        <td>
                            <button type="button" class="btn btn-sm btn-warning me-1"
                                    onclick="loadProductForUpdate('<%=p.getId()%>', '<%=p.getTitle().replace("'", "\\'")%>', <%=p.getQuantity()%>, '<%=p.getSize()%>')">
                                Edit
                            </button>
                            <button type="button" class="btn btn-sm btn-danger"
                                    onclick="deleteProduct('<%=p.getId()%>')">Delete</button>
                        </td>
                    </tr>
            <%  }
            } else { %>
                <tr><td colspan="6" class="text-center">No products found</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>
