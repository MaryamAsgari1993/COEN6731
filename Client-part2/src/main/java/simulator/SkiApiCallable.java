package simulator;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import evaluation.ResultInfo;

//import org.apache.logging.log4j.Logger;

import io.swagger.client.ApiClient;
import io.swagger.client.ApiException;
import io.swagger.client.ApiResponse;
import io.swagger.client.api.SkiersApi;
import io.swagger.client.model.LiftRide;


public class SkiApiCallable implements Callable<List<ResultInfo>> {

	  private final Logger logger = Logger.getLogger(SkiApiCallable.class.getName());
//	  private final CountDownLatch finishCount;
	  private final Counter successThreadCounter;
	  private final Counter failThreadCounter;
	  private SkiersApi apiInstance;
	  private ApiClient client;
	  private int startIDRange;
	  private int endIDRange;
	  private int startTime;
	  private int endTime;
	  private int liftRange;
	  private int numPost;
	  private final Random random = new Random();
	  private final int MAX_RETRIES = 5;
	  AtomicInteger totalPost;


	  public SkiApiCallable(Counter successThreadCounter,
	      Counter failThreadCounter, String urlBase, int startIDRange, int endIDRange, int startTime,
	      int endTime, int liftRange, int numPost, AtomicInteger totalPost) {
//	    this.finishCount = finishCount;
	    this.successThreadCounter = successThreadCounter;
	    this.failThreadCounter = failThreadCounter;
	    this.startIDRange = startIDRange;
	    this.endIDRange = endIDRange;
	    this.startTime = startTime;
	    this.endTime = endTime;
	    this.liftRange = liftRange;
	    this.numPost = numPost;
	    this.apiInstance = new SkiersApi();
	    this.client = apiInstance.getApiClient();
	    client.setBasePath(urlBase);
	    this.totalPost=totalPost;
	  }


	  @Override
	  public List<ResultInfo> call() {
		  
	    int localSuccessThreadCounter = 0;
	    int localFailThreadCounter = 0;
	    List<ResultInfo> result = new ArrayList<>();

	    for (int i = 0; i < numPost; i++) {
	    	int currentPost=totalPost.incrementAndGet();
	    	if(currentPost>10000)
	    		break;
	    	
	    	
	      int skierId = random.ints(startIDRange, endIDRange + 1).findAny().getAsInt();
	      int time = random.ints(startTime, endTime + 1).findAny().getAsInt();
	      int lift = random.ints(1, liftRange + 1).findAny().getAsInt();
	      LiftRide liftRide = new LiftRide();
	      liftRide.setLiftID(lift);
	      liftRide.setTime(time);
	      long requestTime = System.currentTimeMillis();
	      try {
	    	//writeNewLiftRide(LiftRide body, Integer resortID, String seasonID, String dayID, Integer skierID) 
	    	  ApiResponse <Void> response = apiInstance.writeNewLiftRideWithHttpInfo(liftRide, 1, "2022", "1", skierId);
	        localSuccessThreadCounter++;
	        result.add(new ResultInfo(requestTime, System.currentTimeMillis() - requestTime,
	                response.getStatusCode()));
	      } catch (ApiException e) {
	    	//  localFailThreadCounter++;
	       
	        logger.finest("ApiException occurred"+e);
	        e.printStackTrace();
	        
	        
	        //Retry the request up to 5 times before counting it as a failed request
	        int retries = 0;
	        while (retries < MAX_RETRIES) {
	            try {
	                Thread.sleep(1000); // wait for 1 second before retrying
	                ApiResponse <Void> response  = apiInstance.writeNewLiftRideWithHttpInfo(liftRide, 1, "2022", "1", skierId);
	                result.add(new ResultInfo(requestTime, System.currentTimeMillis() - requestTime,
	    	                response.getStatusCode()));
	                localSuccessThreadCounter++;
	                break; // exit the loop if the request is successful
	            } catch (ApiException ex) {
	               // localFailThreadCounter++;
	                logger.finest("ApiException occurred: " + ex);
	                ex.printStackTrace();
	                retries++;
	            } catch (InterruptedException ex) {
	                logger.finest("InterruptedException occurred: " + ex);
	                ex.printStackTrace();
	                Thread.currentThread().interrupt(); // restore the interrupted status
	                break;
	            }
	        }
	        if(retries==5)  
	        {
	        	localFailThreadCounter++;	
	        result.add(new ResultInfo(requestTime, System.currentTimeMillis() - requestTime, e.getCode()));
	        }
	        
	      }
	    }
	    // Synchronize local status to global status
	    successThreadCounter.incrementByValue(localSuccessThreadCounter);
	    failThreadCounter.incrementByValue(localFailThreadCounter);
//	    finishCount.countDown();
	    return result;
	  }

	}
