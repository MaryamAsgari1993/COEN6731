package simulator;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import util.Parameters;
import static java.lang.Thread.MAX_PRIORITY;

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

	 // Create a thread pool with 32 threads
	    ExecutorService pool = Executors.newFixedThreadPool(32);
	    
	    int skierRange = parameters.getNumberSkiers();
	    int startTime = 1;
	    int endTime = 360;
	    int numPost = 1000;

	    /*
	    // create 1 thread to send 500 requests
	     
	     Runnable newThread = new SkiApiRunnable(successThreadCounter, failThreadCounter,
				  parameters.getAddress(), currentStart, currentStart + skierRange - 1, startTime, endTime,
				  parameters.getSkiLifts(), 500, totalPost);
		  pool.execute(newThread);
		*/

    
	    // create 32 threads to send 10k requests
		for (int i = 0; i < parameters.getMaxThreads() ; i++) {
		  Runnable newThread = new SkiApiRunnable(successThreadCounter, failThreadCounter,
				  parameters.getAddress(), currentStart, currentStart + skierRange - 1, startTime, endTime,
				  parameters.getSkiLifts(), numPost, totalPost);
		  pool.execute(newThread);
		  currentStart += skierRange;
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
	    System.out.println("Throughput in Requests Per Second: " + totalThroughput*1000);
	    System.out.println("----------------------------------------------------------------------");
	 

	  }
	  

	}
