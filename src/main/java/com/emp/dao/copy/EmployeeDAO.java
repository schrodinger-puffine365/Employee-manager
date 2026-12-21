package com.emp.dao.copy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.emp.utility.DBConnection;
import com.emp.model.Employee;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
	
	public List<Employee> getAll() throws SQLException {
		List<Employee> list = new ArrayList<>();
		String query = "SELECT * FROM emp";
		
		try (Connection connection = DBConnection.DBsetup(); 
			PreparedStatement statement = connection.prepareStatement(query);
			ResultSet rs = statement.executeQuery()) {
			
				while(rs.next()) {
					Employee e = new Employee(rs.getInt("id"), rs.getString("name"), rs.getString("email"), rs.getString("department"), rs.getDouble("salary"), rs.getDate("joining_date"));
					list.add(e);
				}
				
		}
		return list;
	}
	
	public Employee getById(int id) throws SQLException {
	    Employee e = null;
	    String query = "SELECT * FROM emp WHERE id = ?";

	    try (Connection connection = DBConnection.DBsetup();
	         PreparedStatement statement = connection.prepareStatement(query)) {

	        statement.setInt(1, id);

	        try (ResultSet rs = statement.executeQuery()) {
	            if (rs.next()) {
	                e = new Employee(
	                    rs.getInt("id"),
	                    rs.getString("name"),
	                    rs.getString("email"),
	                    rs.getString("department"),
	                    rs.getDouble("salary"),
	                    rs.getDate("joining_date")
	                );
	            }
	        }
	    }
	    return e;
	}
	
	public void insert(Employee e) throws SQLException {
		String query = "INSERT INTO emp (name, email, department, salary, joining_date) VALUES (?, ?, ?, ?, ?)";
		
		try(Connection connection = DBConnection.DBsetup();
			PreparedStatement statement = connection.prepareStatement(query)) {
				statement.setString(1, e.getName());
				statement.setString(2, e.getEmail());
				statement.setString(3, e.getDepartment());
				statement.setDouble(4, e.getSalary());
				statement.setDate(5, e.getJoiningDate());
				
				statement.executeUpdate();
		}
	}
	
	public void update(Employee e) throws SQLException {
		//e has same id as the old record in DB, and it overrides that record with e's new values
		String query = "UPDATE emp SET name=?, email=?, department=?, salary=?, joining_date=? WHERE id=?";
		
		try(Connection connection = DBConnection.DBsetup();
			PreparedStatement statement = connection.prepareStatement(query)) {
				statement.setString(1, e.getName());
				statement.setString(2, e.getEmail());
				statement.setString(3, e.getDepartment());
				statement.setDouble(4, e.getSalary());
				statement.setDate(5, e.getJoiningDate());
				statement.setInt(6, e.getId());
				
				statement.executeUpdate();
		}
	}
	
	public void delete(Employee e) throws SQLException {
		String query = "DELETE FROM emp WHERE id=?";
		
		try(Connection connection = DBConnection.DBsetup();
			PreparedStatement statement = connection.prepareStatement(query)) {
				statement.setInt(1, e.getId());
				statement.executeUpdate();
		}
	}
	
	public void delete(int id) throws SQLException {
		String query = "DELETE FROM emp WHERE id=?";
		
		try(Connection connection = DBConnection.DBsetup();
			PreparedStatement statement = connection.prepareStatement(query)) {
				statement.setInt(1, id);
				statement.executeUpdate();
		}
	}
}