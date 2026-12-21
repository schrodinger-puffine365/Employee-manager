<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Employee List</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; background: #f5f6fa; color: #222; }
        h1 { margin-bottom: 5px; }
        .top { margin: 20px 0; }
        .btn { display: inline-block; padding: 8px 14px; background: #2d6cdf; color: #fff;
               text-decoration: none; border-radius: 4px; border: none; cursor: pointer; font-size: 14px; }
        .btn.danger { background: #d9534f; }
        .btn.edit { background: #f0ad4e; }
        table { border-collapse: collapse; width: 100%; background: #fff; }
        th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }
        th { background: #2d6cdf; color: #fff; }
        tr:nth-child(even) { background: #f9f9f9; }
        .empty { text-align: center; color: #777; }
        form.inline { display: inline; }
    </style>
</head>
<body>

    <h1>Employee Information Management System</h1>

    <div class="top">
        <a class="btn" href="employee?action=new">+ Add Employee</a>
    </div>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Department</th>
                <th>Salary</th>
                <th>Joining Date</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <%-- loop over the list the servlet stored under "list_of_employees" --%>
            <c:forEach var="emp" items="${list_of_employees}">
                <tr>
                    <td>${emp.id}</td>
                    <td><c:out value="${emp.name}" /></td>
                    <td><c:out value="${emp.email}" /></td>
                    <td><c:out value="${emp.department}" /></td>
                    <td>${emp.salary}</td>
                    <td>${emp.joiningDate}</td>
                    <td>
                        <a class="btn edit" href="employee?action=edit&amp;id=${emp.id}">Edit</a>

                        <%-- delete is a POST, so it needs a small form --%>
                        <form class="inline" method="post" action="employee"
                              onsubmit="return confirm('Delete this employee?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${emp.id}">
                            <button type="submit" class="btn danger">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty list_of_employees}">
                <tr>
                    <td colspan="7" class="empty">No employees found.</td>
                </tr>
            </c:if>
        </tbody>
    </table>

</body>
</html>