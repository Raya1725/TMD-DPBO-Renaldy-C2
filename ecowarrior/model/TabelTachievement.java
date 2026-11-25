package model;

import java.util.ArrayList;

public class TabelTachievement extends DatabaseConnection{

    public ArrayList<Tachievement> getAllData() throws Exception{
        ArrayList<Tachievement> data = new ArrayList<Tachievement>();
        String query = "SELECT * FROM tachievement ORDER BY achievement DESC";
        createQuery(query);
        while(getResultSet().next()){
            Tachievement baru = new Tachievement(getResultSet().getString("username"), getResultSet().getInt("destroyer"), getResultSet().getInt("fire"), getResultSet().getInt("achievement"));
            data.add(baru);
        }
        return data;
    }

    public Tachievement getDataByUsername(String username) throws Exception{
        String query = "SELECT * FROM tachievement WHERE username = ?";
        createQuery(query, username);
        if(!getResultSet().next()){
            return null;
        }
        Tachievement data = new Tachievement(getResultSet().getString("username"), getResultSet().getInt("destroyer"), getResultSet().getInt("fire"), getResultSet().getInt("achievement"));
        return data;
    }

    public void insertData(String username, int destroyer, int fire, int achievement) throws Exception{
        String query = "INSERT INTO tachievement(username, destroyer, fire, achievement) VALUES (?, ?, ?, ?)";
        updateQuery(query, username, destroyer, fire, achievement);
    }

    public void updateData(String username, int destroyer, int fire, int achievement) throws Exception{
        String query = "UPDATE tachievement SET destroyer = ?, fire = ?, achievement = ? WHERE username = ?";
        updateQuery(query, destroyer, fire, achievement, username);
    }

    public void deleteData(String username) throws Exception{
        String query = "DELETE FROM tachievement WHERE username = ?";
        updateQuery(query, username);
    }
}
