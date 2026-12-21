package com.emp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import com.emp.dao.copy.*;
import com.emp.model.Employee;

@WebServlet("/employee")
public class Controller extends HttpServlet {
	EmployeeDAO dao;
	
	@Override
	public void init() throws ServletException {
		dao = new EmployeeDAO();
	}
	
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		// read what the action says, and then update it to the new action to be taken:
		String action = request.getParameter("action");
		if (action == null) action = "list";
		
		try {
		switch (action) {
		    case "new":    // forward to form
		        request.getRequestDispatcher("/WEB-INF/view/employee-form.jsp").forward(request, response);
		        break;
		        
		    case "edit":   // read id, dao.getById, set attribute, forward to form
		    	int id = Integer.parseInt(request.getParameter("id"));
		    	Employee e = dao.getById(id);
		    	
		    	if (e == null) { response.sendRedirect("employee?action=list"); return; }
		    	
		    	request.setAttribute("employee", e);
		    	request.getRequestDispatcher("/WEB-INF/view/employee-form.jsp").forward(request, response);
		    	break;
		    	
		    default:       // dao.getAll, set attribute "employees", forward to list
		    	List<Employee> ee = dao.getAll();	//when action="list" or anything else
		    	request.setAttribute("list_of_employees", ee);
		    	request.getRequestDispatcher("/WEB-INF/view/employee-list.jsp").forward(request, response);
		}
		} catch(SQLException e) {
			throw new ServletException(e);
		}
		
	}
	
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String action = request.getParameter("action");
		if (action == null) {
			response.sendRedirect("employee?action=list");
		    return;
		}
		
		try {
		switch(action) {
			case "insert": {	//read form param, build employee, dao.insert(), redirect to list
				String name = request.getParameter("name");
				String email = request.getParameter("email");
				String department = request.getParameter("department");
				double salary = Double.parseDouble(request.getParameter("salary"));
				Date joiningDate = Date.valueOf(request.getParameter("joiningDate"));
				
				Employee e = new Employee(name, email, department, salary, joiningDate);
				dao.insert(e);
				
				response.sendRedirect("employee?action=list");
				break;
			}
			
			case "update": {	//same. just dao.update()
				int id = Integer.parseInt(request.getParameter("id"));
				String name = request.getParameter("name");
				String email = request.getParameter("email");
				String department = request.getParameter("department");
				double salary = Double.parseDouble(request.getParameter("salary"));
				Date joiningDate = Date.valueOf(request.getParameter("joiningDate"));
				
				Employee e = new Employee(id, name, email, department, salary, joiningDate);
				dao.update(e);
				
				response.sendRedirect("employee?action=list");
				break;
			}
			
			case "delete": // read id, dao.delete, redirect to list
		    	int ID = Integer.parseInt(request.getParameter("id"));
		    	dao.delete(ID);
		    	response.sendRedirect("employee?action=list");
		    	break;
			
			default:
			    response.sendRedirect("employee?action=list");
		}
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		
	}
}
