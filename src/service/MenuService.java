package service;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MenuService {

    public ResultSet getMenu(String vendor) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return null;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM menu WHERE vendor_id = (" +
                            "SELECT vendor_id FROM vendors WHERE vendor_name = ?)"
            );
            ps.setString(1, vendor);

            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addMenuItem(String vendorName, String itemName, int price) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return false;
            }

            String vendorId = findVendorId(conn, vendorName);
            if (vendorId == null) {
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO menu(vendor_id, item_name, price) VALUES(?, ?, ?)"
            );
            ps.setString(1, vendorId);
            ps.setString(2, itemName);
            ps.setInt(3, price);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateMenuPrice(int itemId, int price) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE menu SET price = ? WHERE item_id = ?"
            );
            ps.setInt(1, price);
            ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean removeMenuItem(int itemId) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM menu WHERE item_id = ?"
            );
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private String findVendorId(Connection conn, String vendorName) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT vendor_id FROM vendors WHERE vendor_name = ?"
            );
            ps.setString(1, vendorName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("vendor_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
