package com.emp.model;
import java.sql.Date;

public class Employee {
	//private fields
	
	private int id;
	private String name;
	private String email;
	private String department;
	private double salary;
	private Date joiningDate;
	
	//constructors
	
	public Employee() { } //empty form
	
	public Employee(String name, String email, String department, double salary, Date joiningDate) {	//for new forms
		this.name = name;					// useful when new employee comes
		this.email = email;					// doesn't need to supply id since it's on auto_increment in DB
		this.department = department;
		this.salary = salary;
		this.joiningDate = joiningDate;
	}
	
	public Employee(int id, String name, String email, String department, double salary, Date joiningDate) {	//with id
		this.id = id;						// when the id value comes FROM the database
		this.name = name;					// useful for operations on already existing records
		this.email = email;
		this.department = department;
		this.salary = salary;
		this.joiningDate = joiningDate;
	}

	//getters and setters for each fields
	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
		
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
		
	public String getDepartment() { return department; }
	public void setDepartment(String department) { this.department = department; }
		
	public double getSalary() { return salary; }		
	public void setSalary(double salary) { this.salary = salary; }
		
	public Date getJoiningDate() { return joiningDate; }
	public void setJoiningDate(Date joiningDate) { this.joiningDate = joiningDate; }

	@Override
	public String toString() {
		return "Employee [id=" + id + ", name=" + name + ", email=" + email + ", department=" + department + ", salary="
				+ salary + ", joiningDate=" + joiningDate + "]";
	}
}