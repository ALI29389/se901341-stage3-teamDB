<%@ page contentType="text/html; charset=UTF-8" %>
<%-- UI-1: Login (FR-1) --%>
<%
    String error = (String) request.getAttribute("error");
    String username = (String) request.getAttribute("username");
    if (username == null) {
        username = "";
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page small">
    <h2>Login</h2>
    <form method="post" action="login">
        <label>Username</label>
        <input type="text" name="username" value="<%= username %>">
        <label>Password</label>
        <input type="password" name="password">
        <br><br>
        <button type="submit">Login</button>
    </form>

    <% if (error != null) { %>
    <p class="error"><%= error %></p>
    <% } %>
</div>
</body>
</html>
