package org.example.controller;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ResortList;
import model.Season;
import model.SeasonList;
import model.message.*;



@WebServlet(name = "ResortServlet", value = "ResortServlet")
public class ResortServlet extends HttpServlet {
	
	 private static final int SEASON = -200;
	 private static final int SKIER = -300;

	  protected void doPost(HttpServletRequest hRequest, HttpServletResponse hResponse)
	      throws ServletException, IOException {
	    {
	      
	      String path = hRequest.getPathInfo();
	      

	      Gson gson = new GsonBuilder().setPrettyPrinting().create();
	      String jsonText = "successful operation";

	      if (path == null || path.isEmpty()) {
	    	  hResponse.setStatus(400);
	    	  jsonText = gson.toJson(new InvalidInput());
	      } else {
	        int response = validatePostPath(path);
	        if (response == 200) {
	          String json = hRequest.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
	          if (!validateSeason(json)) {
	            response = 400;
	          } else {
	            response = 201;
	            jsonText = gson.toJson(new ValidSeasonCreation());
	          }
	        }
	        if (response == 400) {
	        	jsonText = gson.toJson(new InvalidInput());
	        } else if (response == 404) {
	        	jsonText = gson.toJson(new ResortNotFound());
	        }
	        hResponse.setStatus(response);
	      }
	      PrintWriter out = hResponse.getWriter();
	      hResponse.setContentType("application/json");
	      hResponse.setCharacterEncoding("UTF-8");
	      out.print(jsonText);
	      out.flush();
	    }
	  }


	  protected void doGet(HttpServletRequest hRequest, HttpServletResponse hResponse)
	      throws ServletException, IOException {
	    String path = hRequest.getPathInfo();
	    Gson gson = new GsonBuilder().setPrettyPrinting().create();

	    String jsonText = null;

	    if (path == null || path.isEmpty()) {
	    	hResponse.setStatus(200);
	    	jsonText = gson.toJson(ResortList.createExample());
	    } else {
	    int	 response = validateGetPath(path);
	    
	    if (response == SKIER) {
  	      response = 200;
  	      jsonText = String.valueOf(78999);
  	    } 
	    else if (response == SEASON) {
	    	response = 200;
	    	jsonText = gson.toJson(SeasonList.getInstance());
  	      } 
  	    
  	    else if (response == 400) {
	    	  jsonText = gson.toJson(new InValidResortId());
	      } else if (response == 404) {
	    	  jsonText = gson.toJson(new ResortNotFound());
	      }

	    }
	    
	    PrintWriter out = hResponse.getWriter();
	    hResponse.setContentType("application/json");
	    hResponse.setCharacterEncoding("UTF-8");
	    out.print(jsonText);
	    out.flush();
	  }

	  protected Integer validateGetPath(String path) {
  	    String[] pathArgs = path.split("/");
  	    if (pathArgs.length == 3) {
  	      return validateSeasonPath(pathArgs);
  	    } else if (pathArgs.length == 7) {
  	      return validateSkierPath(pathArgs);
  	    }
  	    return 400;
  	  }

	  protected Integer validateSeasonPath(String[] pathArgs) {
  	    if (!pathArgs[2].equals("seasons")) {
  	      return 400;
  	    }
  	  else if (!pathArgs[1].equals("1") && !pathArgs[1].equals("2")) {
	      return 404;
	    }
  	    
  	    return SEASON;
  	  }

  	
  	  protected Integer validateSkierPath(String[] pathArgs) {
  	    if (!pathArgs[2].equals("seasons") || !pathArgs[4].equals("day") || !pathArgs[6]
  	        .equals("skiers")) {
  	      return 400;
  	    }
  	  else if (!pathArgs[1].equals("1") && !pathArgs[1].equals("2")) {
	      return 404;
	    }
  	    return SKIER;
  	  }  
	  
  
	  protected Integer validatePostPath(String path) {
	    String[] pathArgs = path.split("/");
	   
	    if (pathArgs.length != 3 || !pathArgs[2].equals("seasons")) {
	      return 400;
	    } else if (!pathArgs[1].equals("1") && !pathArgs[1].equals("2")) {
	      return 404;
	    } else {
	      return 200;
	    }

	  }

	  protected boolean validateSeason(String json) {
	    Season convertedObject = new Gson().fromJson(json, Season.class);
	    return convertedObject.getYear() != null;
	  }
	}
