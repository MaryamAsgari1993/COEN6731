package util;

public class Parameters {
	 public Parameters() {}
	 Integer maxThreads;
	 Integer numberSkiers;
	 Integer skiLifts;
	 Integer meanLifts;
	 String address;
	 String fileName;
	 
	 static public Parameters getInstance(){
		 Parameters Parameters = new Parameters();
		 Parameters.maxThreads = 256;
		 Parameters.numberSkiers = 100000;
		 Parameters.skiLifts = 40;
		 Parameters.address = "http://155.248.237.222:8080";
		 Parameters.fileName = "256.csv";
		 return Parameters;
		 }

	  public Integer getMaxThreads() {
	    return maxThreads;
	  }

	  public void setMaxThreads(Integer maxThreads) {
	    this.maxThreads = maxThreads;
	  }

	  public Integer getNumberSkiers() {
	    return numberSkiers;
	  }

	  public void setNumberSkiers(Integer numberSkiers) {
	    this.numberSkiers = numberSkiers;
	  }

	  public Integer getSkiLifts() {
	    return skiLifts;
	  }

	  public void setSkiLifts(Integer skiLifts) {
	    this.skiLifts = skiLifts;
	  }


	  public String getAddress() {
	    return address;
	  }

	  public void setAddress(String address) {
	    this.address = address;
	  }
	  public String getFileName() {
		    return fileName;
		  }
	  
	  public void setFileName(String fileName) {
		    this.fileName = fileName;
		  }
	}
