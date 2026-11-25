package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

/**
 * Pembungkus koneksi ke database MariaDB db_people_menu.
 * Satu koneksi dan satu Statement dipakai bersama oleh seluruh query.
 */
public class DatabaseConnection {
    private Connection connection = null;
    private PreparedStatement preparedStatement = null;
    private ResultSet resultSet = null;

    /**
     * Membuka koneksi ke database dan menyiapkan Statement.
     * Dilempar ulang sebagai RuntimeException agar kegagalan koneksi tidak diam-diam diabaikan.
     * Kompleksitas: waktu O(1) di sisi Java (selain waktu jaringan), memori O(1).
     */
    public DatabaseConnection(){
        try{
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/dbecowarrior", "app_user", "kunaonatuh1");
        }catch(SQLException e){
            throw new RuntimeException(e);
        }
    }

    public void createQuery(String sql, Object... params) throws Exception, SQLException{
        if(resultSet != null && !resultSet.isClosed()){
            resultSet.close();
        }
        if(preparedStatement != null && !preparedStatement.isClosed()){
            preparedStatement.close();
        }
        preparedStatement = connection.prepareStatement(sql);
        for(int i = 0; i < params.length; i++){
            preparedStatement.setObject(i + 1, params[i]);
        }
        resultSet = preparedStatement.executeQuery();
    }

    public int updateQuery(String sql, Object... params) throws  Exception, SQLException{
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            return stmt.executeUpdate();
        }
    }

    public ResultSet getResultSet(){
        return this.resultSet;
    }

    public void close(){
        try{
            if(resultSet != null){
                resultSet.close();
            }
            if(preparedStatement != null){
                preparedStatement.close();
            }
            if(connection != null){
                connection.close();
            }
        }catch(SQLException e){
            throw new RuntimeException(e);
        }
    }
}