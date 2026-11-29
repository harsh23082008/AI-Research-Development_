package com.airesearch.dao;

import com.airesearch.config.Database;
import java.sql.*;
import java.util.*;

/** Experiment records are scoped to projects the requesting researcher belongs to. */
public class ExperimentDao {
    public List<Map<String,Object>> listForMember(long userId)throws SQLException {
        String sql="SELECT e.id,e.name,e.model_name,e.status,e.accuracy,e.loss,e.created_at,p.title project FROM experiments e JOIN project_members m ON m.project_id=e.project_id AND m.user_id=? JOIN projects p ON p.id=e.project_id ORDER BY e.created_at DESC";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){p.setLong(1,userId);try(ResultSet r=p.executeQuery()){List<Map<String,Object>> rows=new ArrayList<>();while(r.next()){Map<String,Object> m=new LinkedHashMap<>();for(String k:new String[]{"id","name","model_name","status","accuracy","loss","created_at","project"})m.put(k,r.getObject(k));rows.add(m);}return rows;}}
    }
    public void create(long projectId,long userId,String name,String model)throws SQLException {
        String sql="INSERT INTO experiments(project_id,created_by,name,model_name,parameters_json,status) SELECT p.id,?,?,?,'{}','PLANNED' FROM projects p JOIN project_members m ON m.project_id=p.id AND m.user_id=? WHERE p.id=?";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){p.setLong(1,userId);p.setString(2,name);p.setString(3,model);p.setLong(4,userId);p.setLong(5,projectId);if(p.executeUpdate()==0)throw new SQLException("Project access denied.");}
    }
}
