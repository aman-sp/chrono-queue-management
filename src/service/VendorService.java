package service;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class VendorService {

    public ResultSet getVendorDetails(String vendorName) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return null;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM vendors WHERE vendor_name = ?"
            );
            ps.setString(1, vendorName);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePaymentDetails(String vendorName, String upiId) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE vendors SET upi_id = ? WHERE vendor_name = ?"
            );
            ps.setString(1, upiId);
            ps.setString(2, vendorName);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
