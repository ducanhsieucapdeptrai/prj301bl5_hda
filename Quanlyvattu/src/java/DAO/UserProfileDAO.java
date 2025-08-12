package DAO;

import dal.DBContext;
import model.Users;

import java.sql.*;

public class UserProfileDAO extends DBContext {

    public Users getUserProfile(int id) {
        String sql = "SELECT * FROM Users WHERE UserId=? AND IsActive=1";
        try (Connection c = getNewConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Users u = new Users();
                u.setUserId(id);
                u.setFullName(rs.getString("FullName"));
                u.setUserImage(rs.getString("UserImage"));
                u.setEmail(rs.getString("Email"));
                u.setPhone(rs.getString("Phone"));
                u.setDateOfBirth(rs.getDate("DateOfBirth")); // returns java.sql.Date
                u.setGender(rs.getString("Gender"));
                u.setAddress(rs.getString("Address"));
                u.setRoleId(rs.getInt("RoleId"));
                return u;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateUserProfile(Users u) {
        String sql = "UPDATE Users SET FullName=?, Phone=?, DateOfBirth=?, Gender=?, Address=? WHERE UserId=?";
        try (Connection c = getNewConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, u.getFullName());
            ps.setString(2, u.getPhone());

            // ensure we pass java.sql.Date (not java.util.Date)
            if (u.getDateOfBirth() != null) {
                ps.setDate(3, u.getDateOfBirth());
            } else {
                ps.setNull(3, Types.DATE);
            }

            ps.setString(4, u.getGender());
            ps.setString(5, u.getAddress());
            ps.setInt(6, u.getUserId());

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateUserImage(int userId, String fileName) {
        String sql = "UPDATE Users SET UserImage=? WHERE UserId=?";
        try (Connection c = getNewConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, fileName);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
