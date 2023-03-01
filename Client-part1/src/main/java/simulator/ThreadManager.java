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
	    int firstPhase = 32;
	    int secondPhase=parameters.getMaxThreads();
	    int currentStart=1;
	    ExecutorService pool = Executors.newFixedThreadPool(firstPhase+secondPhase);
	    
	    // create 32 threads that each send 1000 Post requests and terminate.
	    int skierRange = parameters.getNumberSkiers() / firstPhase;
	    int startTime = 1;
	    int endTime = 60;
	    int numPost = 1000;
	    

	    final CountDownLatch phaseLatch = new CountDownLatch((int)Math.ceil(1));
	    for (int i = 0; i < 1; i++){
	    	Runnable newThread = new SkiApiRunnable(phaseLatch ,successThreadCounter, failThreadCounter,
		    		  parameters.getAddress(), 1, 1 + skierRange - 1, startTime, endTime,
		    		  parameters.getSkiLifts(), 500);
	    	 pool.execute(newThread);
	    }
	    try {
			phaseLatch.await();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    
   

 /*   
	    // Phase one
	    try {
	    	currentStart = 1;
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
	    skierRange = parameters.getNumberSkiers() / secondPhase;
	    startTime = 61;
	    endTime = 360;
	    int numRequestsPerThread  = 68000/secondPhase;
	    int remainder = 68000 % secondPhase;
//	    System.out.println("numRequestsPerThread"+numRequestsPerThread);
	    //Phase two.
	    try {
	    	
		    // Wait until remaining threads post remaining requests.
		    final CountDownLatch phaseLatch = new CountDownLatch((int)Math.ceil(secondPhase));
		    for (int i = 0; i < secondPhase; i++) {
		    numPost = numRequestsPerThread + (i < remainder ? 1 : 0);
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
*/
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
	    System.out.println("Throughput in Requests Per Second: " + totalThroughput*1000);
	    System.out.println("----------------------------------------------------------------------");
	 

	  }
	  

	}
