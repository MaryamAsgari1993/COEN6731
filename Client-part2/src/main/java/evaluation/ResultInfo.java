package evaluation;


public class ResultInfo implements Comparable<ResultInfo>{

  private long startTime;
  private long latency;
  private int responseCode;
  
  public ResultInfo(long startTime, long latency, int responseCode) {
	    this.startTime = startTime;
	    this.latency = latency;
	    this.responseCode = responseCode;
	  }


  @Override
  public String toString() {
    return startTime + ",POST," + latency + "," + responseCode + "\n";
  }


  public long startTime() {
    return startTime;
  }


  public long latency() {
    return latency;
  }


  public int responseCode() {
    return responseCode;
  }



  @Override
  public int compareTo(ResultInfo resultInfo) {
    if(this.latency - resultInfo.latency>0)
      return 1;
    else if(this.latency - resultInfo.latency==0)
      return  0;
    else
      return -1;
  }
}
