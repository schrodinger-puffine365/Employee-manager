# Employee Information Management System

A dynamic web application built with the **MVC (Model-View-Controller)** architecture, integrating **Servlets, JSP and JDBC** with a MySQL database.

*Advanced Java (BE05000131), Practical 09*

## Aim

Build a dynamic web application following the MVC architecture that integrates Servlets, JSP, and JDBC to maintain an Employee Information Management System.

## Features

- View all employees in a table
- Add a new employee
- Edit an existing employee (the form comes pre-filled)
- Delete an employee, with a confirmation prompt
- Redirect after every change, so refreshing the page never re-submits a form
- `PreparedStatement` for all database writes, which protects against SQL injection
- JSP pages hidden under `WEB-INF`, so they can only be reached through the servlet

## Tech Stack

| Part | Technology |
| --- | --- |
| Language | Java |
| Web layer | Jakarta Servlet, JSP, JSTL |
| Database access | JDBC |
| Database | MySQL |
| Server | Apache Tomcat 10+ |
| IDE | Eclipse IDE for Enterprise Java and Web Developers |

## MVC Architecture

![MVC architecture diagram](mvc-architecture.png)

The diagram shows a separate business service layer between the servlet and the DAO. This project keeps things simpler: the servlet calls the DAO directly.

### The MVC split

| Layer | What it is | Files in this project |
| --- | --- | --- |
| **Model** | Represents the **data and business logic** of the application, i.e. a data class plus database access | `Employee.java`, `EmployeeDAO.java`, `DBConnection.java` |
| **View** | Represents the **presentation layer**, what the user sees, i.e. JSPs that only display things | `employee-list.jsp`, `employee-form.jsp` |
| **Controller** | Handles **user requests** and coordinates between Model and View, i.e. a servlet that handles requests, calls the DAO and picks the JSP | `Controller.java` |

**JSPs never talk to the database, and servlets never print HTML.** The servlet gets the request, asks the DAO for data, puts it in a request attribute, and forwards it to a JSP. The JSP then renders it.

## Project Structure

```
EmployeeManagement_ServletMVC/
├── src/main/java/
│   ├── com.emp.model/
│   │   └── Employee.java
│   ├── com.emp.dao/
│   │   └── EmployeeDAO.java
│   ├── com.emp.utility/
│   │   └── DBConnection.java
│   ├── com.emp.controller/
│   │   └── Controller.java
│   └── db.properties.example
└── src/main/webapp/
    └── WEB-INF/
        ├── lib/                (JSTL and MySQL connector jars)
        └── view/
            ├── employee-list.jsp
            └── employee-form.jsp
```

Putting the JSPs under `WEB-INF/view/` means users can't open them directly by URL. They can only reach them through the servlet, which is the point of MVC.

### What can be reached by URL

- **Files in the webapp root** (`src/main/webapp/`, outside `WEB-INF`), such as JSPs, CSS, images and JS. The URL follows the file path.
- **Servlets**, but only at the URL they are mapped to, with `@WebServlet("/employee")` or in `web.xml`. The URL doesn't come from the package or class name, so the controller is reachable only at `/employee`.

### What can't be reached by URL

- **Everything under `WEB-INF/`.** The servlet specification forbids the container from serving it directly. If someone requests `/WEB-INF/view/employee-list.jsp`, Tomcat returns a 404. Only server-side code can reach those files, through `RequestDispatcher.forward()`.
- **All Java classes.** Eclipse compiles `src/main/java` into `WEB-INF/classes` when it deploys, so the model, DAO and utility classes sit inside the protected area. They are never exposed.

## Database

Database: `employee`, table: `emp`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | INT | Primary key, auto increment |
| `name` | VARCHAR(100) | Not null |
| `email` | VARCHAR(100) | Not null |
| `department` | VARCHAR(50) | |
| `salary` | DECIMAL(10,2) | |
| `joining_date` | DATE | |

## Model and DAO

The model class holds data, and the DAO moves data to and from the database. The model holds the data of **one** employee as a whole, while the DAO pulls data from the database and packs it into an object.

| Layer | What it does with `Employee` |
| --- | --- |
| **DAO** | Reads a row from the `ResultSet` and packs it into an `Employee` object (or unpacks one to write into SQL) |
| **Servlet** | Receives the form fields, packs them into an `Employee`, hands it to the DAO |
| **JSP** | Receives `Employee` objects and displays their fields, e.g. `${emp.name}` |

The model has **no logic and no database code**. It only holds data. That's why it's called the Model in MVC: it represents the thing the app is about.

### Think of it as a form template

- **Class** `Employee` = the blank form (it has slots for id, name, email, etc.)
- **Object** = one filled-in form (one employee's details)
- **A `List<Employee>`** = a stack of filled forms, which is what the list page shows

### What the model contains

- Private fields, one per database column
- Getters and setters for each field
- A no-argument constructor, a constructor without `id` (for new employees), and a constructor with `id` (for rows that already exist in the database)

### The lifecycle of one employee

| Step | What happens |
| --- | --- |
| 1 | The user fills the "Add" form, and the servlet builds an `Employee` |
| 2 | The DAO runs `INSERT` without the `id` column |
| 3 | Later, `getAll()` reads the row back |
| 4 | The user clicks Edit or Delete |

So the id flows **from the database outward**, never from the user at creation time.

### DAO methods

| Method | Purpose | SQL used |
| --- | --- | --- |
| `getAll()` | Returns every employee as a `List<Employee>` | `SELECT * FROM emp` |
| `getById(int id)` | Returns a single employee, used to fill the edit form | `SELECT * FROM emp WHERE id = ?` |
| `insert(Employee e)` | Adds a new employee record | `INSERT INTO emp (...) VALUES (?, ?, ?, ?, ?)` |
| `update(Employee e)` | Modifies an existing employee record | `UPDATE emp SET ... WHERE id = ?` |
| `delete(int id)` | Removes an employee record | `DELETE FROM emp WHERE id = ?` |

## Controller

### What the servlet does

For each request it does the same three things:

1. Reads what the user wants, from the `action` parameter plus any form fields.
2. Calls the right DAO method.
3. Either **forwards** to a JSP (for pages that display something) or **redirects** to the list (after a change).

`doGet` handles actions that show something to the client. `doPost` handles form submits and deletes: it reads the form fields, builds an `Employee`, calls the DAO and **redirects** to the list.

### Request flow for each operation

| Action | Request | Servlet does | Ends with |
| --- | --- | --- | --- |
| List all | `GET /employee?action=list` | `dao.getAll()` and sets the attribute | forward to `employee-list.jsp` |
| Show add form | `GET /employee?action=new` | nothing to fetch | forward to `employee-form.jsp` |
| Show edit form | `GET /employee?action=edit&id=5` | `dao.getById(5)` and sets the attribute | forward to `employee-form.jsp` |
| Save (add) | `POST /employee` with form field `action=insert` | reads form params, builds `Employee`, `dao.insert()` | **redirect** to list |
| Update (edit) | `POST /employee` with form field `action=update` | same, `dao.update()` | **redirect** to list |
| Delete | `POST /employee` with form field `action=delete` | `dao.delete(id)` | **redirect** to list |

As per the action, the request is routed to its destination. So both `doGet` and `doPost` fetch the action first. If no action is given, the request is treated as a request for the list, because without an action the client can't reach any JSP page.

**Rule:** pages that *display* something use **forward**, and actions that *change* something (insert, update, delete) use **redirect**. Showing the empty form is a display, so it forwards.

### Note on `doGet` and `doPost`

In `doGet`, a missing action is changed to `list`, which then falls through the switch to the default case. From there the servlet fetches all employees, sets the attribute, and forwards to the JSP.

In `doPost`, a missing action is not changed to `list`, because there is no list case in `doPost`. Instead the user is redirected to the list URL. At `employee?action=list` the request arrives at `doGet` and runs the default case. `doPost` has no code that displays a list. It only changes data. Showing the list is `doGet`'s job, so `doPost` hands the user over to `doGet` with a redirect.

## Views

- **`employee-list.jsp`** shows all employees in a table, with an **Add Employee** button and **Edit** and **Delete** buttons on each row. It loops over the list the servlet sends, using JSTL.
- **`employee-form.jsp`** is used for both adding and editing. When editing, the fields come pre-filled. A hidden `action` field (`insert` or `update`) tells `doPost` what to do, and a hidden `id` field is added only when editing.

## Getting Started

1. **Prerequisites:** JDK, Eclipse IDE for Enterprise Java and Web Developers, Apache Tomcat 10+, and MySQL.
2. **Create the database:** create a database named `employee` and a table `emp` with the columns listed in the Database section above.
3. **Configure the connection:** copy `db.properties.example` to `db.properties` in the same folder and fill in your own values.

   | Key | Example value |
   | --- | --- |
   | `db.url` | `jdbc:mysql://localhost:3306/employee` |
   | `db.username` | `root` |
   | `db.password` | your MySQL password |

   `db.properties` is listed in `.gitignore`, so your password is never committed.
4. **Check the libraries:** the MySQL Connector/J jar and the Jakarta JSTL jars must be in `src/main/webapp/WEB-INF/lib/`.
5. **Run:** import the project into Eclipse, then right-click it and choose **Run As → Run on Server**, and select Tomcat.
6. **Open the app:** `http://localhost:8080/<project-name>/employee`

## Ideas for Extension

- Search or filter employees by name or department
- Server-side validation with error messages on the form
- A separate service layer between the controller and the DAO, as in the diagram
