package model;

import java.util.Arrays;
import java.util.List;

public class APIStats {
	
	private List<EndpointStats> endpointStats = null;
	public APIStats() {}

    static public APIStats createExample() {
    	APIStats API = new APIStats();
    	API.endpointStats = Arrays.asList(new EndpointStats( "/resorts",
    			 "GET",
    			 11,
    			 198));
        return API;
    }
}

