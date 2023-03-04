package simulator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import evaluation.CSVGenerator;
import evaluation.Evaluator;
import evaluation.ResultInfo;
import io.swagger.client.model.LiftRide;
import util.Parameters;

import static java.lang.Thread.MAX_PRIORITY;

import java.io.IOException;

public class ThreadManager implements Runnable {

	  private final Parameters parameters;
	  private final Counter successThreadCounter = new Counter();
	  private final Counter failThreadCounter = new Counter();
	  private AtomicInteger totalPost=new AtomicInteger(0);
	  
	  public ThreadManager(Parameters parameters) {
	    this.parameters = parameters;
	  }

	  @Override
	  public void run() {
	    
	    long initializationTime = System.currentTimeMillis();

	    int currentStart=1;
	    ExecutorService pool = Executors.newFixedThreadPool(32);
	    
	    List<Future<List<ResultInfo>>> response = new ArrayList<>();
	    
	    int skierRange = parameters.getNumberSkiers();
	    int startTime = 1;
	    int endTime = 60;
	    int numPost = 1000;
	    
  /* 
	 //  create 1 thread to send 500 request
	   
		    	Callable<List<ResultInfo>> newThread = new SkiApiCallable(successThreadCounter, failThreadCounter,
		    		  parameters.getAddress(), currentStart, currentStart + skierRange - 1, startTime, endTime,
		    		  parameters.getSkiLifts(), 500, totalPost);
		      
		      response.add(pool.submit(newThread));
	*/	    




	   

	    	 
	    	// create 32 threads to send 10k requests
	    for (int i = 0; i < parameters.getMaxThreads(); i++) {
		    	Callable<List<ResultInfo>> newThread = new SkiApiCallable(successThreadCounter, failThreadCounter,
		    		  parameters.getAddress(), currentStart, currentStart + skierRange - 1, startTime, endTime,
		    		  parameters.getSkiLifts(), numPost, totalPost);
		      currentStart += skierRange;
		      response.add(pool.submit(newThread));
		    }
	 	  

		 // Terminate threads
	    pool.shutdown();
	    while (!pool.isTerminated()) {
	      try {
	        pool.awaitTermination(MAX_PRIORITY, TimeUnit.HOURS);
	      } catch (InterruptedException e) {
	        e.printStackTrace();
	      }
	    }

	    // Calculate the Wall Time.
	    long wallTime = System.currentTimeMillis() - initializationTime;
	    int totalRequest=successThreadCounter.getCounter()+failThreadCounter.getCounter();
	    double totalThroughput=(double)totalRequest/wallTime;

	    System.out.println("\u001B[35mNumber of Successful Requests Sent: " + successThreadCounter.getCounter());
	    System.out.println("----------------------------------------------------------------------");
	    System.out.println("Number of Unsuccessful Requests: " + failThreadCounter.getCounter());
	    System.out.println("----------------------------------------------------------------------");
	    System.out.println("Total Run Time (WallTime): " + wallTime + "ms");
	    System.out.println("----------------------------------------------------------------------");
	    System.out.println("Throughput in Requests Per Second: " + totalThroughput*1000 );
	    System.out.println("----------------------------------------------------------------------");
	    System.out.println("----------------------------------------------------------------------");
	    try {
	        Evaluator evaluator = new Evaluator(response);
	        System.out.println("Mean Response Time: " + evaluator.meanResponseTime() + "ms");
	        System.out.println("----------------------------------------------------------------------");
	        System.out.println("Median Response Time: " + evaluator.medianResponseTime()+ "ms");
	        System.out.println("----------------------------------------------------------------------");
	 //       System.out.println("Throughput in Requests Per Second: " + (double)evaluator.NumberOfRequest()/(double)wallTime);
	 //       System.out.println("----------------------------------------------------------------------");
	        System.out.println("P99 (99th percentile) Response Time: " + evaluator.P99ResponseTime()+ "ms");
	        System.out.println("----------------------------------------------------------------------");
	        System.out.println("Min Response Time: " + evaluator.minResponeTime()+ "ms");
	        System.out.println("----------------------------------------------------------------------");
	        System.out.println("Max Response Time: " + evaluator.maxResponeTime()+ "ms");
	        System.out.println("----------------------------------------------------------------------");

	       

	      } catch (ExecutionException e) {
	        e.printStackTrace();
	      } catch (InterruptedException e) {
	        e.printStackTrace();
	      }

	      
	      CSVGenerator csvGenerator = new CSVGenerator();
	      try {
	    	  csvGenerator.writeFile("", parameters.getFileName(), response);
	      } catch (IOException e) {
	        e.printStackTrace();
	      } catch (ExecutionException e) {
	        e.printStackTrace();
	      } catch (InterruptedException e) {
	        e.printStackTrace();
	      }

	    }

	  }
