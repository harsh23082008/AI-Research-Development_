package com.airesearch.dao;
import com.airesearch.config.Database;import java.sql.*;import java.util.*;
public class TrainingDao{
 public List<Map<String,Object>> list(long user)throws SQLException{String sql="SELECT j.id,j.model_name,j.epochs,j.status,j.progress,j.learning_rate,j.batch_size,j.optimizer,j.loss_function,j.metrics_json,j.created_at,p.title project,d.name dataset FROM training_jobs j JOIN project_members m ON m.project_id=j.project_id AND m.user_id=? JOIN projects p ON p.id=j.project_id JOIN datasets d ON d.id=j.dataset_id ORDER BY j.created_at DESC LIMIT 200";try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setLong(1,user);try(ResultSet r=s.executeQuery()){List<Map<String,Object>> out=new ArrayList<>();while(r.next()){Map<String,Object> m=new LinkedHashMap<>();for(String k:new String[]{"id","model_name","epochs","status","progress","learning_rate","batch_size","optimizer","loss_function","metrics_json","created_at","project","dataset"})m.put(k,r.getObject(k));out.add(m);}return out;}}}
 public List<Map<String,Object>> projects(long user)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("SELECT p.id,p.title FROM projects p JOIN project_members m ON m.project_id=p.id WHERE m.user_id=? ORDER BY p.title")){s.setLong(1,user);try(ResultSet r=s.executeQuery()){List<Map<String,Object>> a=new ArrayList<>();while(r.next()){Map<String,Object> x=new HashMap<>();x.put("id",r.getLong(1));x.put("title",r.getString(2));a.add(x);}return a;}}}
 public List<Map<String,Object>> datasets(long user,long project)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("SELECT d.id,d.name FROM datasets d JOIN project_members m ON m.project_id=d.project_id WHERE m.user_id=? AND d.project_id=? ORDER BY d.name")){s.setLong(1,user);s.setLong(2,project);try(ResultSet r=s.executeQuery()){List<Map<String,Object>> a=new ArrayList<>();while(r.next()){Map<String,Object>x=new HashMap<>();x.put("id",r.getLong(1));x.put("name",r.getString(2));a.add(x);}return a;}}}
 public long create(long project,long dataset,long user,String model,int epochs,double rate,int batch,String optimizer,String loss)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("INSERT INTO training_jobs(project_id,dataset_id,created_by,model_name,epochs,learning_rate,batch_size,optimizer,loss_function) SELECT p.id,d.id,?,?,?,?,?,?,? FROM projects p JOIN project_members m ON m.project_id=p.id AND m.user_id=? JOIN datasets d ON d.id=? AND d.project_id=p.id WHERE p.id=?",Statement.RETURN_GENERATED_KEYS)){s.setLong(1,user);s.setString(2,model);s.setInt(3,epochs);s.setDouble(4,rate);s.setInt(5,batch);s.setString(6,optimizer);s.setString(7,loss);s.setLong(8,user);s.setLong(9,dataset);s.setLong(10,project);if(s.executeUpdate()==0)throw new SQLException("Project or dataset access denied.");try(ResultSet k=s.getGeneratedKeys()){k.next();return k.getLong(1);}}}
 public boolean start(long id)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("UPDATE training_jobs SET status='RUNNING',started_at=CURRENT_TIMESTAMP WHERE id=? AND status='QUEUED'")){s.setLong(1,id);return s.executeUpdate()==1;}}
 public void progress(long id,int p)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("UPDATE training_jobs SET progress=? WHERE id=? AND status='RUNNING'")){s.setInt(1,p);s.setLong(2,id);s.executeUpdate();}}
 public void complete(long id,String metrics,double accuracy,double loss)throws SQLException {
  try(Connection c=Database.getConnection()) {
   c.setAutoCommit(false);
   try {
    try(PreparedStatement s=c.prepareStatement("UPDATE training_jobs SET status='COMPLETED',progress=100,metrics_json=?,completed_at=CURRENT_TIMESTAMP WHERE id=? AND status='RUNNING'")) {
     s.setString(1,metrics); s.setLong(2,id); if(s.executeUpdate()!=1){c.rollback();return;}
    }
    try(PreparedStatement e=c.prepareStatement("INSERT INTO experiments(project_id,dataset_id,training_job_id,created_by,name,model_name,parameters_json,accuracy,loss,status) SELECT project_id,dataset_id,id,created_by,CONCAT(model_name,' · simulated run #',id),model_name,JSON_OBJECT('epochs',epochs,'learningRate',learning_rate,'batchSize',batch_size,'optimizer',optimizer,'lossFunction',loss_function),?,?, 'COMPLETED' FROM training_jobs WHERE id=?")) {
     e.setDouble(1,accuracy); e.setDouble(2,loss); e.setLong(3,id); e.executeUpdate();
    }
    try(PreparedStatement l=c.prepareStatement("INSERT INTO experiment_logs(experiment_id,level,message) SELECT id,'INFO','Simulated training completed. Metrics are synthetic.' FROM experiments WHERE training_job_id=?")) {
     l.setLong(1,id); l.executeUpdate();
    }
    c.commit();
   } catch(SQLException e) { c.rollback(); throw e; }
  }
 }
 public void fail(long id,String message){try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("UPDATE training_jobs SET status='FAILED',failure_message=?,completed_at=CURRENT_TIMESTAMP WHERE id=? AND status='RUNNING'")){s.setString(1,message);s.setLong(2,id);s.executeUpdate();}catch(SQLException ignored){}}
 public boolean cancel(long id,long user)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement("UPDATE training_jobs SET status='CANCELLED',completed_at=CURRENT_TIMESTAMP WHERE id=? AND created_by=? AND status='QUEUED'")){s.setLong(1,id);s.setLong(2,user);return s.executeUpdate()==1;}}
}
