package evaluation;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;



public class Evaluator {


  private List<ResultInfo> entries;


  public Evaluator(List<Future<List<ResultInfo>>> input)
      throws ExecutionException, InterruptedException {
	  entries = new ArrayList<>();
    for (Future<List<ResultInfo>> list : input) {
      for (ResultInfo resultInfo : list.get()) {
    	  entries.add(resultInfo);
      }
    }
    Collections.sort(entries);
  }

  /**
   * Mean response time (millisecs)
   */
  public double meanResponseTime() {
    long sum = 0;
    for(ResultInfo resultInfo:entries) {
      sum+=resultInfo.latency();
    }
    return (double)sum/(double)entries.size();
  }

  /**
   * Median response time (millisecs)
   */
  public double medianResponseTime(){
    if(entries.size()%2==1) {
      return entries.get(entries.size()/2).latency();
    }
    return (entries.get(entries.size()/2).latency() + entries.get(entries.size()/2-1).latency())*0.5;
  }

  /**
   * Total number of requests
   */
  public long NumberOfRequest(){
    return entries.size();
  }

  /**
   * p99 (99th percentile) response time (millisecs)
   */
  public long P99ResponseTime() {
    return entries.get((int)Math.ceil(entries.size()*0.99)).latency();
  }
  /**
   * Min response time (millisecs)
   */
  public long minResponeTime() {
    return entries.get(0).latency();
  }
  /**
   * Max response time (millisecs)
   */
  public long maxResponeTime() {
    return entries.get(entries.size()-1).latency();
  }

}
