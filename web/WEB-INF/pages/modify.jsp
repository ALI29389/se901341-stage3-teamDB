<%@ page contentType="text/html; charset=UTF-8" import="java.util.*, model.*" %>
<%-- UI-4: Modify a booking (FR-4) --%>
<%
    Booking booking = (Booking) request.getAttribute("booking");
    List<TimeSlot> slots = (List<TimeSlot>) request.getAttribute("slots");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Modify Booking - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page">
    <h2>Modify Booking</h2>

    <% if (error != null) { %>
    <p class="error"><%= error %></p>
    <% } %>

    <% if (booking != null && slots != null) { %>
    <p>Booking No. <%= booking.getBookingId() %>: <b><%= booking.getPitchName() %></b>,
       <%= booking.getBookingDate() %>, <%= booking.getTimeLabel() %></p>

    <form method="post" action="booking">
        <input type="hidden" name="action" value="modify">
        <input type="hidden" name="id" value="<%= booking.getBookingId() %>">

        New date <input type="date" name="date" value="<%= booking.getBookingDate() %>">
        &nbsp; New time
        <select name="slotId">
            <% for (TimeSlot s : slots) { %>
            <option value="<%= s.getSlotId() %>" <%= s.getSlotId() == booking.getSlotId() ? "selected" : "" %>><%= s.getLabel() %></option>
            <% } %>
        </select>
        <br><br>
        <button type="submit">Save</button>
        <a class="button" href="booking?action=my">Back</a>
    </form>
    <% } else { %>
    <a class="button" href="booking?action=my">Back to My Bookings</a>
    <% } %>
</div>
</body>
</html>
