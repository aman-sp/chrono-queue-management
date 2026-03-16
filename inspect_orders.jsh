import java.sql.*;
Connection c = DriverManager.getConnection("jdbc:mysql://localhost:3306/chrono", "root", "1234");
Statement s = c.createStatement();
ResultSet rs = s.executeQuery("SELECT order_id, student_id, vendor_id, total_price, payment_method, status, created_at FROM orders ORDER BY order_id");
while (rs.next()) {
    System.out.println(rs.getInt("order_id") + " | " + rs.getString("student_id") + " | " + rs.getString("vendor_id") + " | " + rs.getInt("total_price") + " | " + rs.getString("payment_method") + " | " + rs.getString("status") + " | " + rs.getTimestamp("created_at"));
}
/exit
