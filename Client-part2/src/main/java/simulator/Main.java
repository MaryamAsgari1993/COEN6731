package simulator;

import util.Parameters;

public class Main {
	 public static void main(String[] args)  {
		 
	     Parameters parameters = Parameters.getInstance();      
	     ThreadManager threadManager = new ThreadManager(parameters);
	     threadManager.run();
	     
	}
}


