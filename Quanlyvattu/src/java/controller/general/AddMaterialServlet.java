package controller.general;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import model.Material;
import model.Users;
import model.MaterialStatus;
import model.Category;
import model.SubCategory;
import model.Unit;

import DAO.MaterialDAO;
import DAO.CategoryDAO;
import DAO.MaterialStatusDAO;
import DAO.NotificationDAO;
import DAO.UnitDAO;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@WebServlet(name = "AddMaterialServlet", urlPatterns = {"/material-add"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10, // 10MB
        maxRequestSize = 1024 * 1024 * 50)               // 50MB
public class AddMaterialServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Users currentUser = (session != null) ? (Users) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            response.sendRedirect("login");
            return;
        }

        try {
            CategoryDAO categoryDAO = new CategoryDAO();
            MaterialStatusDAO statusDAO = new MaterialStatusDAO();
            UnitDAO unitDAO = new UnitDAO();

            List<Category> categories = categoryDAO.getAllCategories();
            List<SubCategory> subcategories = categoryDAO.getAllSubCategories();
            List<MaterialStatus> statuses = statusDAO.getAllStatuses();
            List<Unit> units = unitDAO.getAllUnits();

            request.setAttribute("categories", categories);
            request.setAttribute("statuses", statuses);
            request.setAttribute("units", units);

            // Tạo JSON subcategory cho JS
            StringBuilder subcategoriesJson = new StringBuilder();
            subcategoriesJson.append("[");
            for (int i = 0; i < subcategories.size(); i++) {
                SubCategory sub = subcategories.get(i);
                if (sub == null || sub.getSubCategoryName() == null) {
                    continue;
                }

                subcategoriesJson.append("{");
                subcategoriesJson.append("\"id\":").append(sub.getSubCategoryId()).append(",");
                subcategoriesJson.append("\"name\":\"").append(sub.getSubCategoryName().replace("\"", "\\\"")).append("\",");
                subcategoriesJson.append("\"categoryId\":").append(sub.getCategoryId());
                subcategoriesJson.append("}");
                if (i < subcategories.size() - 1) {
                    subcategoriesJson.append(",");
                }
            }
            subcategoriesJson.append("]");
            request.setAttribute("subcategoriesJson", subcategoriesJson.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Error loading form data: " + e.getMessage());
        }

        request.setAttribute("pageContent", "/add-material.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Users currentUser = (session != null) ? (Users) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            response.sendRedirect("login");
            return;
        }

        try {
            // Lấy dữ liệu từ form
            String materialName = request.getParameter("materialName");
            int subCategoryId = Integer.parseInt(request.getParameter("subCategoryId"));
            int statusId = Integer.parseInt(request.getParameter("statusId"));
            int unitId = Integer.parseInt(request.getParameter("unitId"));
            String description = request.getParameter("description");

            // Xử lý ảnh
            String imagePath = null;
            Part filePart = request.getPart("image");

            if (filePart != null && filePart.getSize() > 0) {
                String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                String fileExtension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf(".")) : "";
                String uniqueFileName = "material_" + UUID.randomUUID().toString() + fileExtension;

                String uploadPath = getServletContext().getRealPath("") + File.separator + "assets" + File.separator + "images" + File.separator + "materials";
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                String filePath = uploadPath + File.separator + uniqueFileName;
                try (InputStream fileContent = filePart.getInputStream()) {
                    Files.copy(fileContent, Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);
                }

                imagePath = "assets/images/materials/" + uniqueFileName;
            } else {
                imagePath = "assets/images/materials/default.png";
            }

            // Tạo Material object
            Material material = new Material();
            material.setMaterialName(materialName);
            material.setSubCategoryId(subCategoryId);
            material.setStatusId(statusId);
            material.setUnitId(unitId);
            material.setDescription(description);
            material.setImage(imagePath);
            material.setQuantity(0); // Mặc định 0
            material.setCreatedAt(Timestamp.from(Instant.now()));
            material.setUpdatedAt(Timestamp.from(Instant.now()));

            MaterialDAO materialDAO = new MaterialDAO();
            boolean success = materialDAO.addMaterial(material);

            if (success) {
                try {
                    NotificationDAO notiDAO = new NotificationDAO();
                    notiDAO.createMaterialNotification(material.getMaterialId(), material.getMaterialName());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                request.setAttribute("successMessage", "Material added successfully!");
                request.setAttribute("material", null);
            } else {
                request.setAttribute("errorMessage", "Failed to add material. Please try again.");
                request.setAttribute("material", material);
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Error processing form: " + e.getMessage());
        }

        doGet(request, response); // Load lại trang
    }
}
