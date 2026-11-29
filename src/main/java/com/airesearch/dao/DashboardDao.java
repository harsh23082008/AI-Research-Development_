package com.airesearch.dao;

import com.airesearch.config.Database;
import java.sql.*;
import java.util.*;

public class DashboardDao {
    public Map<String,Long> adminCounts() throws SQLException {
        Map<String,Long> m=new LinkedHashMap<>();
        try(Connection c=Database.getConnection();Statement s=c.createStatement()) {
            for(String[] x:new String[][]{{"users","users"},{"researchers","users WHERE role='RESEARCHER'"},{"projects","projects"},{"datasets","datasets"},{"activeJobs","training_jobs WHERE status IN ('QUEUED','RUNNING')"},{"resources","resources"}})
                try(ResultSet r=s.executeQuery("SELECT COUNT(*) FROM "+x[1])){r.next();m.put(x[0],r.getLong(1));}
        } return m;
    }
    public Map<String,Long> researcherCounts(long id) throws SQLException {
        Map<String,Long> m=new LinkedHashMap<>();
        String[][] q={{"projects","SELECT COUNT(*) FROM project_members WHERE user_id=?"},{"datasets","SELECT COUNT(*) FROM datasets d JOIN project_members pm ON pm.project_id=d.project_id WHERE pm.user_id=?"},{"experiments","SELECT COUNT(*) FROM experiments WHERE created_by=?"},{"jobs","SELECT COUNT(*) FROM training_jobs WHERE created_by=?"}};
        try(Connection c=Database.getConnection()) { for(String[] x:q)try(PreparedStatement p=c.prepareStatement(x[1])){p.setLong(1,id);try(ResultSet r=p.executeQuery()){r.next();m.put(x[0],r.getLong(1));}} }
        return m;
    }
}
