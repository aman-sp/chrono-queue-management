import java.sql.*;
Connection c = DriverManager.getConnection("jdbc:mysql://localhost:3306/chrono", "root", "1234");
Statement s = c.createStatement();
ResultSet rs = s.executeQuery("SELECT vendor_id, vendor_name, upi_id FROM vendors ORDER BY vendor_id");
while (rs.next()) {
    System.out.println(rs.getString(1) + " | " + rs.getString(2) + " | " + rs.getString(3));
}
/exit
