package com.airesearch.dao;

import com.airesearch.config.Database;
import java.sql.*;
import java.util.*;

public class ProjectDao {
    public List<Map<String,Object>> list(boolean admin,long userId)throws SQLException{
        String sql="SELECT p.id,p.title,p.description,p.status,p.start_date,p.end_date,u.full_name owner,(SELECT COUNT(*) FROM project_members pm WHERE pm.project_id=p.id) member_count FROM projects p JOIN users u ON u.id=p.owner_id "+(admin?"":"JOIN project_members mine ON mine.project_id=p.id AND mine.user_id=? ")+"ORDER BY p.created_at DESC LIMIT 300";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){if(!admin)p.setLong(1,userId);try(ResultSet r=p.executeQuery()){List<Map<String,Object>> out=new ArrayList<>();while(r.next()){Map<String,Object> m=new LinkedHashMap<>();for(String k:new String[]{"id","title","description","status","start_date","end_date","owner","member_count"})m.put(k,r.getObject(k));out.add(m);}return out;}}
    }
    public void create(String title,String description,long owner,String status)throws SQLException{
        try(Connection c=Database.getConnection()){c.setAutoCommit(false);try(PreparedStatement p=c.prepareStatement("INSERT INTO projects(title,description,owner_id,status) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){p.setString(1,title);p.setString(2,description);p.setLong(3,owner);p.setString(4,status);p.executeUpdate();try(ResultSet keys=p.getGeneratedKeys()){keys.next();long id=keys.getLong(1);try(PreparedStatement m=c.prepareStatement("INSERT INTO project_members(project_id,user_id,team_role) VALUES(?,?,'OWNER')")){m.setLong(1,id);m.setLong(2,owner);m.executeUpdate();}}c.commit();}catch(Exception e){c.rollback();throw e;}}
    }
    public void assign(long project,long user,String role)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO project_members(project_id,user_id,team_role) SELECT p.id,u.id,? FROM projects p JOIN users u ON u.id=? WHERE p.id=? AND u.role='RESEARCHER' AND u.status='ACTIVE'")){p.setString(1,role);p.setLong(2,user);p.setLong(3,project);if(p.executeUpdate()==0)throw new SQLException("Project or active researcher not found.");}
    }
    public void remove(long project,long user)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM project_members WHERE project_id=? AND user_id=? AND team_role<>'OWNER'")){p.setLong(1,project);p.setLong(2,user);p.executeUpdate();}
    }
    public void updateStatus(long project,String status)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE projects SET status=? WHERE id=?")){p.setString(1,status);p.setLong(2,project);p.executeUpdate();}
    }
    public void delete(long project)throws SQLException{
        try(Connection c=Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement jobs=c.prepareStatement("DELETE FROM training_jobs WHERE project_id=?")){jobs.setLong(1,project);jobs.executeUpdate();}
                try(PreparedStatement datasets=c.prepareStatement("DELETE FROM datasets WHERE project_id=?")){datasets.setLong(1,project);datasets.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("DELETE FROM projects WHERE id=?")){p.setLong(1,project);p.executeUpdate();}
                c.commit();
            } catch(SQLException e) { c.rollback(); throw e; }
        }
    }
    public List<Map<String,Object>> members(long project)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT u.id,u.full_name,u.email,pm.team_role FROM project_members pm JOIN users u ON u.id=pm.user_id WHERE pm.project_id=? ORDER BY pm.joined_at")){p.setLong(1,project);try(ResultSet r=p.executeQuery()){List<Map<String,Object>> a=new ArrayList<>();while(r.next()){Map<String,Object> m=new LinkedHashMap<>();m.put("id",r.getLong(1));m.put("name",r.getString(2));m.put("email",r.getString(3));m.put("role",r.getString(4));a.add(m);}return a;}}
    }
    public List<Map<String,Object>> researchers()throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT id,full_name,email FROM users WHERE role='RESEARCHER' AND status='ACTIVE' ORDER BY full_name");ResultSet r=p.executeQuery()){List<Map<String,Object>> a=new ArrayList<>();while(r.next()){Map<String,Object> m=new HashMap<>();m.put("id",r.getLong(1));m.put("name",r.getString(2));m.put("email",r.getString(3));a.add(m);}return a;}
    }
}
