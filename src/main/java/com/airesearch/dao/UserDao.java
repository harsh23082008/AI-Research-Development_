package com.airesearch.dao;

import com.airesearch.config.Database;
import com.airesearch.model.User;
import java.sql.*;
import java.util.*;

public class UserDao {
    private User map(ResultSet r) throws SQLException { return new User(r.getLong("id"),r.getString("full_name"),r.getString("email"),r.getString("role"),r.getString("status")); }
    public Optional<User> authenticate(String email, String password) throws SQLException {
        String sql="SELECT id,full_name,email,password_hash,role,status FROM users WHERE email=?";
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,email);
            try(ResultSet r=p.executeQuery()) { if(!r.next() || !"ACTIVE".equals(r.getString("status"))) return Optional.empty();
                if(!com.airesearch.util.Passwords.verify(password,r.getString("password_hash"))) return Optional.empty();
                return Optional.of(map(r));
            }
        }
    }
    public List<User> findAll(String query,String role,String status) throws SQLException {
        String sql="SELECT id,full_name,email,role,status FROM users WHERE (?='' OR full_name LIKE ? OR email LIKE ?) AND (?='' OR role=?) AND (?='' OR status=?) ORDER BY created_at DESC LIMIT 500";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            String q=query==null?"":query.strip(); p.setString(1,q);p.setString(2,"%"+q+"%");p.setString(3,"%"+q+"%");
            String ro=role==null?"":role, st=status==null?"":status; p.setString(4,ro);p.setString(5,ro);p.setString(6,st);p.setString(7,st);
            try(ResultSet r=p.executeQuery()){List<User> users=new ArrayList<>();while(r.next())users.add(map(r));return users;}
        }
    }
    public void create(String name,String email,String hash,String role) throws SQLException {
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,?)")) {
            p.setString(1,name);p.setString(2,email);p.setString(3,hash);p.setString(4,role);p.executeUpdate();
        }
    }
    public void updateStatus(long id,String status) throws SQLException {
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE users SET status=? WHERE id=? AND role<>'ADMIN'")) {p.setString(1,status);p.setLong(2,id);p.executeUpdate();}
    }
    public void update(long id,String name,String email,String role) throws SQLException {
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE users SET full_name=?,email=?,role=? WHERE id=?")) {p.setString(1,name);p.setString(2,email);p.setString(3,role);p.setLong(4,id);p.executeUpdate();}
    }
    public void delete(long id) throws SQLException {
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM users WHERE id=? AND role<>'ADMIN'")) {p.setLong(1,id);p.executeUpdate();}
    }
}
