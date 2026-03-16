package service;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class OrderService {

    public int createOrder(String studentId, String vendor, int total, String method) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return -1;
            }

            String vendorId = findVendorId(conn, vendor);
            if (vendorId == null) {
                return -1;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO orders(student_id,vendor_id,total_price,payment_method,payment_status,status) " +
                            "VALUES(?, ?, ?, ?, ?, 'Preparing')",
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, studentId);
            ps.setString(2, vendorId);
            ps.setInt(3, total);
            ps.setString(4, formatPaymentMethod(method));
            ps.setString(5, formatPaymentStatus(method));

            int updatedRows = ps.executeUpdate();
            if (updatedRows == 0) {
                return -1;
            }

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public ResultSet getOrdersForVendor(String vendorName) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return null;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM orders WHERE vendor_id = (" +
                            "SELECT vendor_id FROM vendors WHERE vendor_name = ?" +
                            ") ORDER BY order_id"
            );
            ps.setString(1, vendorName);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE orders SET status = ? WHERE order_id = ?"
            );
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getRevenueForVendor(String vendorName, String scope) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return 0;
            }

            String baseQuery =
                    "SELECT COALESCE(SUM(total_price), 0) AS total_revenue " +
                            "FROM orders WHERE vendor_id = (" +
                            "SELECT vendor_id FROM vendors WHERE vendor_name = ?)";

            String scopedQuery = baseQuery;
            if ("today".equalsIgnoreCase(scope)) {
                scopedQuery += " AND DATE(created_at) = CURDATE()";
            } else if ("week".equalsIgnoreCase(scope)) {
                scopedQuery += " AND DATE(created_at) >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)";
            }

            PreparedStatement ps = conn.prepareStatement(scopedQuery);
            ps.setString(1, vendorName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total_revenue");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private String findVendorId(Connection conn, String vendor) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT vendor_id FROM vendors WHERE vendor_name = ?"
            );
            ps.setString(1, vendor);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("vendor_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String formatPaymentMethod(String method) {
        if ("online".equalsIgnoreCase(method)) {
            return "Pay Online";
        }
        if ("counter".equalsIgnoreCase(method)) {
            return "Pay at Counter";
        }
        return method;
    }

    private String formatPaymentStatus(String method) {
        if ("online".equalsIgnoreCase(method)) {
            return "Paid";
        }
        if ("counter".equalsIgnoreCase(method)) {
            return "Pending";
        }
        return "Pending";
    }
}
