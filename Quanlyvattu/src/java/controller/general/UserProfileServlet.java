package controller.general;

import DAO.UserProfileDAO;
import Helper.AuthorizationHelper;
import Helper.ImageHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Users;

import java.io.IOException;
import java.sql.Date;

@WebServlet("/user-profile")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024)
public class UserProfileServlet extends HttpServlet {

    private final UserProfileDAO dao = new UserProfileDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!AuthorizationHelper.isLoggedIn(req)) {
            resp.sendRedirect("login");
            return;
        }

        Users me = (Users) req.getSession().getAttribute("currentUser");

        Users profile = dao.getUserProfile(me.getUserId());
        req.setAttribute("user", profile);
        req.setAttribute("pageContent", "/user_profile.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        Users me = (Users) req.getSession().getAttribute("currentUser");
        int userId = me.getUserId();

        Part imagePart = req.getPart("profileImage");
        if (imagePart != null && imagePart.getSize() > 0) {
            ImageHelper imgHelper = new ImageHelper(this);
            String baseName = "user_" + userId;
            try {
                String savedName = imgHelper.processImageUpload(imagePart, baseName);
                dao.updateUserImage(userId, savedName);
                    
                    HttpSession session = req.getSession();
                    Users currentUser = (Users) session.getAttribute("currentUser");
                    currentUser.setUserImage(savedName); 
                    session.setAttribute("currentUser", currentUser); 
                    session.setAttribute("userImage", savedName); 

                    req.setAttribute("msgImage", "Profile picture updated successfully!");
                 
                    
                

            } catch (Exception e) {
                req.setAttribute("errorImage", "Failed to upload image: " + e.getMessage());
            }
        }

        String fullName = req.getParameter("fullName");
        String phone = req.getParameter("phone");
        String dobParam = req.getParameter("dateOfBirth");
        Date dob = (dobParam == null || dobParam.isEmpty())
                ? null
                : Date.valueOf(dobParam);
        String gender = req.getParameter("gender");
        String address = req.getParameter("address");

        if (fullName == null || fullName.trim().length() < 2) {
            req.setAttribute("errorProfile", "Full name must be at least 2 characters!");
        } else {
            Users toUpdate = new Users();
            toUpdate.setUserId(userId);
            toUpdate.setFullName(fullName.trim());
            toUpdate.setPhone(phone != null ? phone.trim() : "");
            toUpdate.setDateOfBirth(dob);
            toUpdate.setGender(gender);
            toUpdate.setAddress(address != null ? address.trim() : "");

            dao.updateUserProfile(toUpdate);
            req.setAttribute("msgProfile", "Profile updated successfully!");
        }

        doGet(req, resp);
    }
}
