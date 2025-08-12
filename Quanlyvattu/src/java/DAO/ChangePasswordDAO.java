package DAO;

import dal.DBContext;
import model.Users;
import utils.HashUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ChangePasswordDAO extends DBContext {
    //getemail
    public Users getUserByEmail(String email) {
        String sql = "SELECT UserId, FullName, Email, Password, RoleId FROM Users WHERE Email = ? AND IsActive = 1";

        try (Connection conn = getNewConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Users user = new Users();
                    user.setUserId(rs.getInt("UserId"));
                    user.setFullName(rs.getString("FullName"));
                    user.setEmail(rs.getString("Email"));
                    user.setPassword(rs.getString("Password"));
                    user.setRoleId(rs.getInt("RoleId"));
                    return user;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching user: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }
//verifypass current
    public boolean verifyCurrentPassword(String email, String currentPassword) {
        Users user = getUserByEmail(email);
        if (user == null) {
            return false;
        }

        String storedPassword = user.getPassword();

        if (isHashedPassword(storedPassword)) {
            String hashedInput = HashUtil.hashPassword(currentPassword);
            return hashedInput.equals(storedPassword);
        } else {
            return currentPassword.equals(storedPassword);
        }
    }
//updatepass
    public boolean updatePassword(String email, String newPassword) {
        String sql = "UPDATE Users SET Password = ? WHERE Email = ? AND IsActive = 1";

        try (Connection conn = getNewConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String hashedPassword = HashUtil.hashPassword(newPassword);

            ps.setString(1, hashedPassword);
            ps.setString(2, email.trim());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Password updated successfully for email: " + email);
                return true;
            } else {
                System.out.println("User not found with email: " + email);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
//ishash 
    private boolean isHashedPassword(String password) {
        return password != null &&
               password.length() == 64 &&
               password.matches("[0-9a-fA-F]+");
    }
//check email 
    public boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Email = ? AND IsActive = 1";

        try (Connection conn = getNewConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
   //getuserinfo basic
    public Users getUserBasicInfo(String email) {
        String sql = "SELECT UserId, FullName, Email, RoleId FROM Users WHERE Email = ? AND IsActive = 1";

        try (Connection conn = getNewConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Users user = new Users();
                    user.setUserId(rs.getInt("UserId"));
                    user.setFullName(rs.getString("FullName"));
                    user.setEmail(rs.getString("Email"));
                    user.setRoleId(rs.getInt("RoleId"));
                    return user;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error fetching basic user info: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }
}
