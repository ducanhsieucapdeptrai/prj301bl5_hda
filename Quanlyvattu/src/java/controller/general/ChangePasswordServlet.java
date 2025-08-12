package controller.general;

import DAO.ChangePasswordDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import model.Users;

@WebServlet("/change-password")
public class ChangePasswordServlet extends HttpServlet {

    private ChangePasswordDAO changePasswordDAO;

    @Override
    public void init() throws ServletException {
        changePasswordDAO = new ChangePasswordDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isUserLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("pageContent", "/change_password.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isUserLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");

            HttpSession session = request.getSession();
            Users currentUser = (Users) session.getAttribute("currentUser");
            String email = currentUser.getEmail();

            String validationError = validateInput(currentPassword, newPassword, confirmPassword);
            if (validationError != null) {
                request.setAttribute("error", validationError);
                request.setAttribute("pageContent", "/change_password.jsp");
                request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
                return;
            }

            if (!changePasswordDAO.verifyCurrentPassword(email, currentPassword)) {
                request.setAttribute("error", "Incorrect current password!");
                request.setAttribute("pageContent", "/change_password.jsp");
                request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
                return;
            }

            boolean success = changePasswordDAO.updatePassword(email, newPassword);

            if (success) {
                request.setAttribute("message", "Password changed successfully!");
                System.out.println("User " + email + " changed password successfully");
            } else {
                request.setAttribute("error", "An error occurred while changing the password. Please try again!");
            }

        } catch (Exception e) {
            System.err.println("Error in ChangePasswordServlet: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "A system error occurred. Please try again later!");
        }

        request.setAttribute("pageContent", "/change_password.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }

    private boolean isUserLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    private String validateInput(String currentPassword, String newPassword, String confirmPassword) {
        if (isNullOrEmpty(currentPassword)) {
            return "Please enter your current password!";
        }

        if (isNullOrEmpty(newPassword)) {
            return "Please enter your new password!";
        }

        if (isNullOrEmpty(confirmPassword)) {
            return "Please confirm your new password!";
        }

        if (newPassword.length() < 6) {
            return "New password must be at least 6 characters long!";
        }

        if (!newPassword.equals(confirmPassword)) {
            return "New password and confirmation do not match!";
        }

        if (newPassword.equals(currentPassword)) {
            return "New password must be different from the current password!";
        }

        return null;
    }

    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
