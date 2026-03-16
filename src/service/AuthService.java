package service;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    public ResultSet login(String id,String pass){

        try{

            Connection conn = DBConnection.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM users WHERE user_id=? AND password=?"
            );

            ps.setString(1,id);
            ps.setString(2,pass);

            return ps.executeQuery();

        }
        catch(Exception e){
            e.printStackTrace();
        }

        return null;
    }
}