package com.airesearch.dao;

import com.airesearch.config.Database;
import java.sql.*;
import java.util.*;

/** Owns resource persistence so request controllers do not contain SQL. */
public class ResourceDao {
    private static final String COLUMNS = "id,name,type,description,capacity,available_capacity,unit,status";

    public List<Map<String,Object>> list() throws SQLException {
        try (Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement("SELECT "+COLUMNS+" FROM resources ORDER BY created_at DESC"); ResultSet r=p.executeQuery()) {
            List<Map<String,Object>> rows=new ArrayList<>(); while(r.next()) rows.add(row(r)); return rows;
        }
    }
    public Optional<Map<String,Object>> find(long id) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement("SELECT "+COLUMNS+" FROM resources WHERE id=?")) {
            p.setLong(1,id); try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(row(r)):Optional.empty();}
        }
    }
    public void save(long id,String name,String type,String description,double capacity,double available,String unit,String status) throws SQLException {
        String sql=id==0?"INSERT INTO resources(name,type,description,capacity,available_capacity,unit,status) VALUES(?,?,?,?,?,?,?)":"UPDATE resources SET name=?,type=?,description=?,capacity=?,available_capacity=?,unit=?,status=? WHERE id=?";
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,name);p.setString(2,type);p.setString(3,description);p.setDouble(4,capacity);p.setDouble(5,available);p.setString(6,unit);p.setString(7,status);if(id!=0)p.setLong(8,id);
            if(p.executeUpdate()==0 && id!=0) throw new SQLException("Resource not found.");
        }
    }
    public void delete(long id) throws SQLException {
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM resources WHERE id=?")){p.setLong(1,id);if(p.executeUpdate()==0)throw new SQLException("Resource not found.");}
    }
    private Map<String,Object> row(ResultSet r)throws SQLException {Map<String,Object> m=new LinkedHashMap<>();for(String k:COLUMNS.split(","))m.put(k,r.getObject(k));return m;}
}
