package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection(){

        try{

            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/chrono",
                    "root",
                    "1234"
            );

            return conn;

        }
        catch(Exception e){
            e.printStackTrace();
        }

        return null;
    }
}