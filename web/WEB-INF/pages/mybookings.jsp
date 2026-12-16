<%@ page contentType="text/html; charset=UTF-8" import="java.util.*, model.*" %>
<%-- UI-4: My Bookings, modify and cancel (FR-4) --%>
<%
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    String error = (String) request.getAttribute("error");
    String message = (String) request.getAttribute("message");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Bookings - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page">
    <h2>My Bookings</h2>

    <% if (message != null) { %>
    <p class="success"><%= message %></p>
    <% } %>
    <% if (error != null) { %>
    <p class="error"><%= error %></p>
    <% } %>

    <% if (bookings == null || bookings.isEmpty()) { %>
    <p>You don't have any bookings yet.</p>
    <% } else { %>
    <table>
        <tr>
            <th>No.</th>
            <th>Pitch</th>
            <th>Date</th>
            <th>Time</th>
            <th>Status</th>
            <th>Action</th>
        </tr>
        <% for (Booking b : bookings) { %>
        <tr>
            <td><%= b.getBookingId() %></td>
            <td><%= b.getPitchName() %></td>
            <td><%= b.getBookingDate() %></td>
            <td><%= b.getTimeLabel() %></td>
            <td><%= b.getStatus() %></td>
            <td>
                <% if (b.isConfirmed()) { %>
                <a class="button" href="booking?action=modify&id=<%= b.getBookingId() %>">Modify</a>
                <form method="post" action="booking" class="inline" onsubmit="return confirm('Cancel this booking?');">
                    <input type="hidden" name="action" value="cancel">
                    <input type="hidden" name="id" value="<%= b.getBookingId() %>">
                    <button type="submit" class="red">Cancel</button>
                </form>
                <% } else { %>
                -
                <% } %>
            </td>
        </tr>
        <% } %>
    </table>
    <p class="note">Modify and Cancel work only before the booking time.</p>
    <% } %>
</div>
</body>
</html>
