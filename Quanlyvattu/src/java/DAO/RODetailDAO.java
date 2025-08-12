package DAO;

import dal.DBContext;
import model.RepairOrderDetail;
import model.RepairOrderList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RODetailDAO extends DBContext {

    /**
     * Truy vấn chi tiết vật tư của một Repair Order.
     */
    public List<RepairOrderDetail> getRepairDetailsByROId(int roId) {
        List<RepairOrderDetail> list = new ArrayList<>();
        String sql = """
       SELECT rod.ROId, rod.MaterialId, rod.Quantity, rod.UnitPrice,
               m.MaterialName, u.Name AS UnitName,
               (rod.Quantity * rod.UnitPrice) AS Total
        FROM RepairOrderDetail rod
        JOIN Materials m ON rod.MaterialId = m.MaterialId
        JOIN Units u ON m.Unit_id = u.Unit_id
        WHERE rod.ROId = ?
        """;

        try (Connection conn = getNewConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RepairOrderDetail detail = new RepairOrderDetail();
                    detail.setRoId(rs.getInt("ROId"));
                    detail.setMaterialId(rs.getInt("MaterialId"));
                    detail.setQuantity(rs.getInt("Quantity"));
                    detail.setUnitPrice(rs.getDouble("UnitPrice"));
                    detail.setMaterialName(rs.getString("MaterialName"));
                    detail.setUnitName(rs.getString("UnitName"));
                    detail.setTotal(rs.getDouble("Total"));
                    list.add(detail);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi lấy chi tiết RO: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }

}
