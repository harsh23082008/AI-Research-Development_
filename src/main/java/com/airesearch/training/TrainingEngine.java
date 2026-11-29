package com.airesearch.training;
import com.airesearch.dao.TrainingDao;import java.util.concurrent.*;
/** Small asynchronous simulator; metrics are synthetic and must never be interpreted as model evaluation. */
public class TrainingEngine implements AutoCloseable{
 private final ExecutorService pool=Executors.newFixedThreadPool(2);private final ConcurrentMap<Long,Future<?>> jobs=new ConcurrentHashMap<>();private final TrainingDao dao;
 public TrainingEngine(TrainingDao dao){this.dao=dao;}
 public void submit(long id){Future<?> f=pool.submit(()->{try{if(!dao.start(id))return;java.util.Random random=new java.util.Random(id);for(int i=1;i<=10;i++){Thread.sleep(500);dao.progress(id,i*10);}double accuracy=.72+random.nextDouble()*.23,loss=.08+random.nextDouble()*.42;dao.complete(id,String.format(java.util.Locale.ROOT,"{\"simulated\":true,\"accuracy\":%.4f,\"loss\":%.4f}",accuracy,loss),accuracy,loss);}catch(InterruptedException e){Thread.currentThread().interrupt();}catch(Exception e){dao.fail(id,"Simulation failed; see server logs.");}finally{jobs.remove(id);}});jobs.put(id,f);}
 public boolean cancel(long id,long user){
  try { if(!dao.cancel(id,user)) return false; Future<?> f=jobs.remove(id); if(f!=null) f.cancel(false); return true; }
  catch(Exception e){return false;}
 }
 @Override public void close(){pool.shutdownNow();}
}
