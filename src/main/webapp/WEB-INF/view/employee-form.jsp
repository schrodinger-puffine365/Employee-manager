<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- "employee" is set by the servlet only when editing; it is null when adding --%>
<c:set var="isEdit" value="${not empty employee}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${isEdit ? 'Edit' : 'Add'} Employee</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; background: #f5f6fa; color: #222; }
        .card { max-width: 420px; background: #fff; padding: 25px; border-radius: 6px;
                box-shadow: 0 1px 4px rgba(0,0,0,0.15); }
        label { display: block; margin-top: 14px; font-weight: bold; }
        input { width: 100%; padding: 8px; margin-top: 5px; box-sizing: border-box; }
        .actions { margin-top: 22px; }
        .btn { display: inline-block; padding: 8px 16px; background: #2d6cdf; color: #fff;
               text-decoration: none; border-radius: 4px; border: none; cursor: pointer; font-size: 14px; }
        .btn.cancel { background: #888; margin-left: 8px; }
    </style>
</head>
<body>

    <div class="card">
        <h2>${isEdit ? 'Edit Employee' : 'Add Employee'}</h2>

        <form method="post" action="employee">

            <%-- tells doPost which case to run: insert or update --%>
            <input type="hidden" name="action" value="${isEdit ? 'update' : 'insert'}">

            <%-- only when editing: which row to update --%>
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${employee.id}">
            </c:if>

            <label for="name">Name</label>
            <input type="text" id="name" name="name" required
                   value="<c:out value='${employee.name}' />">

            <label for="email">Email</label>
            <input type="email" id="email" name="email" required
                   value="<c:out value='${employee.email}' />">

            <label for="department">Department</label>
            <input type="text" id="department" name="department" required
                   value="<c:out value='${employee.department}' />">

            <label for="salary">Salary</label>
            <input type="number" id="salary" name="salary" step="0.01" min="0" required
                   value="${employee.salary}">

            <label for="joiningDate">Joining Date</label>
            <input type="date" id="joiningDate" name="joiningDate" required
                   value="${employee.joiningDate}">

            <div class="actions">
                <button type="submit" class="btn">${isEdit ? 'Update' : 'Save'}</button>
                <a class="btn cancel" href="employee?action=list">Cancel</a>
            </div>
        </form>
    </div>

</body>
</html>