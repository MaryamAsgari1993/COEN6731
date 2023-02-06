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

@WebServlet(name = "StatisticServlet", value = "StatisticServlet")

public class StatisticsServlet extends HttpServlet {
	


	   @Override
	    protected void doGet(HttpServletRequest hRequest, HttpServletResponse hResponse)
	    	      throws ServletException, IOException {
		   String path = hRequest.getPathInfo();
		    Gson gson = new GsonBuilder().setPrettyPrinting().create();

		    String jsonText = null;

		    if (path == null || path.isEmpty()) {
		    	hResponse.setStatus(200);
		    	jsonText = gson.toJson(APIStats.createExample());
		    }
		    PrintWriter out = hResponse.getWriter();
		    hResponse.setContentType("application/json");
		    hResponse.setCharacterEncoding("UTF-8");
		    out.print(jsonText);
		    out.flush();
		    }

}