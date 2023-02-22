package org.example.controller;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.*;
import model.message.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.stream.Collectors;

@WebServlet(name = "SkierServlet", value = "SkierServlet")

public class SkierServrlet extends HttpServlet {
	
	 private static final int VERTICAL = -200;
	 private static final int SKIER = -300;

	    @Override   
	    protected void doPost(HttpServletRequest hRequest, HttpServletResponse hResponse)
			      throws ServletException, IOException {
			    String path = hRequest.getPathInfo();

			    Gson gson = new GsonBuilder().setPrettyPrinting().create();
			    String jsonText = null;
			    int response = 0;
			    if (path == null || path.isEmpty()) {
			      response = 400;
			    } else {
			      response = validatePostPath(path);
			    }
			    if (response == SKIER) {
			      String json = hRequest.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
			      if (!validateLiftRide(json)) {
			        response = 400;
			      } else {
			        response = 201;
			        jsonText="Write successful";
			      }
			    }
			    if (response == 400) {
			    	jsonText = gson.toJson(new InvalidInput());
			    }
			    else if (response == 404) {
		  	    	  jsonText = gson.toJson(new DataNotFound());
		  	      }
			    
			    hResponse.setStatus(response);
			    hResponse.setContentType("text/plain");
			    PrintWriter out = hResponse.getWriter();
			    hResponse.setContentType("application/json");
			    hResponse.setCharacterEncoding("UTF-8");
			    out.print(jsonText);
			    out.flush();
			  }
	
	    protected void doGet(HttpServletRequest hRequest, HttpServletResponse hResponse)
	    	      throws ServletException, IOException {
	    	    String path = hRequest.getPathInfo();
	    	    Gson gson = new GsonBuilder().setPrettyPrinting().create();

	    	    String jsonText = null;
	    	    int response = 0;
	    	    if (path == null || path.isEmpty()) {
	    	    	
	    	      response = 400;
	    	    } else {
	    	      response = validateGetPath(path);
	    	    }
	    	    if (response == SKIER) {
	    	      response = 200;
	    	      jsonText = String.valueOf(34507);
	    	    } else if (response == VERTICAL) {
	    	      response = 200;
	    	      jsonText = "{}";
	    	    } else if (response == 400) {
	    	    	jsonText = gson.toJson(new InvalidInput());
	    	    } else if (response == 404) {
	  	    	  jsonText = gson.toJson(new DataNotFound());
	  	      }
	    	    hResponse.setStatus(response);
	    	    hResponse.setContentType("text/plain");
	    	    PrintWriter out = hResponse.getWriter();
	    	    hResponse.setContentType("application/json");
	    	    hResponse.setCharacterEncoding("UTF-8");
	    	    out.print(jsonText);
	    	    out.flush();

	    	  }


	    	  protected Integer validateGetPath(String path) {
	    	    String[] pathArgs = path.split("/");
	    	    if (pathArgs.length == 3) {
	    	      return validateVerticalPath(pathArgs);
	    	    } else if (pathArgs.length == 8) {
	    	      return validateSkierPath(pathArgs);
	    	    }
	    	    return 400;
	    	  }


	    	 
	    	  protected Integer validateVerticalPath(String[] pathArgs) {
	    	    if (!pathArgs[2].equals("vertical")) {
	    	      return 400;
	    	    }
	    	    return VERTICAL;
	    	  }

	    	
	    	  protected Integer validateSkierPath(String[] pathArgs) {
	    	    if (!pathArgs[2].equals("seasons") || !pathArgs[4].equals("days") || !pathArgs[6]
	    	        .equals("skiers")) {
	    	      return 400;
	    	    }
	    	    return SKIER;
	    	  }


	    	  protected Integer validatePostPath(String path) {
	    	    String[] pathArgs = path.split("/");
	    	    if (pathArgs.length == 8) {
	    	      return validateSkierPath(pathArgs);
	    	    }
	    	    return 400;
	    	  }

	    	
	    	  protected boolean validateLiftRide(String json) {
	    	    LiftRide convertedObject = new Gson().fromJson(json, LiftRide.class);
	    	    return convertedObject.getLiftID() != null && convertedObject.getTime() != null;
	    	  }

}
