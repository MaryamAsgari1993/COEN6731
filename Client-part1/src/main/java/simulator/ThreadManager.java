package simulator;
import java.util.concurrent.*;

import io.swagger.client.model.LiftRide;
import util.Parameters;

import static java.lang.Thread.MAX_PRIORITY;

public class ThreadManager implements Runnable {

	  private final Parameters parameters;
	  private final Counter successThreadCounter = new Counter();
	  private final Counter failThreadCounter = new Counter();
	  
	  public ThreadManager(Parameters parameters) {
	    this.parameters = parameters;
	  }

	  @Override
	  public void run() {
	    
	    long initializationTime = System.currentTimeMillis();
	    int firstPhase = 5;
	    int secondPhase=parameters.getMaxThreads();
	    
	    ExecutorService pool = Executors.newFixedThreadPool(firstPhase+secondPhase);
	    
	    // create 32 threads that each send 1000 Post requests and terminate.
	    int skierRange = parameters.getNumberSkiers() / firstPhase;
	    int startTime = 1;
	    int endTime = 60;
	    int numPost = 100;

	    // Phase one
	    try {
	    	int currentStart = 1;
		    // Wait until 32 threads post 1000 requests.
		    final CountDownLatch phaseLatch = new CountDownLatch((int)Math.ceil(firstPhase));
		    for (int i = 0; i < firstPhase; i++) {
		      Runnable newThread = new SkiApiRunnable(phaseLatch, successThreadCounter, failThreadCounter,
		    		  parameters.getAddress(), currentStart, currentStart + skierRange - 1, startTime, endTime,
		    		  parameters.getSkiLifts(), numPost);
		      pool.execute(newThread);
		      currentStart += skierRange;
		    }
		    phaseLatch.await();	
		    
	    } catch (InterruptedException e) {
	      e.printStackTrace();
	    }


	    // Create remaining threads
	    skierRange = parameters.getNumberSkiers() / (parameters.getMaxThreads() - 32);
	    startTime = 61;
	    endTime = 360;
	    numPost = parameters.getNumberSkiers() -32000;
	    
	    //Phase two.
	    try {
	    	int currentStart = 1;
		    // Wait until remaining threads post remaining requests.
		    final CountDownLatch phaseLatch = new CountDownLatch((int)Math.ceil(firstPhase));
		    for (int i = 0; i < secondPhase; i++) {
		      Runnable newThread = new SkiApiRunnable(phaseLatch, successThreadCounter, failThreadCounter,
		    		  parameters.getAddress(), currentStart, currentStart + skierRange - 1, startTime, endTime,
		    		  parameters.getSkiLifts(), numPost);
		      pool.execute(newThread);
		      currentStart += skierRange;
		    }
		    phaseLatch.await();	
	    } catch (InterruptedException e) {
	      e.printStackTrace();
	    }

	    // Wait for the finishing of all phases.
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
	    System.out.println("Throughput in Requests Per Second: " + totalThroughput  + "ms");
	    System.out.println("----------------------------------------------------------------------");
	 

	  }
	  

	}
