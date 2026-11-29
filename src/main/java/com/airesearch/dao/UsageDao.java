package com.airesearch.dao;

import com.airesearch.config.Database;
import java.sql.*;
import java.util.*;

/** Aggregates only persisted resource_usage events for the administrator report. */
public class UsageDao {
    public List<Map<String,Object>> last30Days() throws SQLException {
        String sql="SELECT r.name,r.type,r.unit,r.capacity,COALESCE(SUM(u.amount),0) used FROM resources r LEFT JOIN resource_usage u ON u.resource_id=r.id AND u.recorded_at>=DATE_SUB(CURRENT_DATE,INTERVAL 30 DAY) GROUP BY r.id,r.name,r.type,r.unit,r.capacity ORDER BY r.name";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()) {
            List<Map<String,Object>> rows=new ArrayList<>();while(r.next()){Map<String,Object> m=new LinkedHashMap<>();for(String k:new String[]{"name","type","unit","capacity","used"})m.put(k,r.getObject(k));rows.add(m);}return rows;
        }
    }
}
