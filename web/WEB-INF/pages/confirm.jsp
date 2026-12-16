<%@ page contentType="text/html; charset=UTF-8" import="model.*" %>
<%-- UI-3: Confirm Booking (FR-3) --%>
<%
    Pitch pitch = (Pitch) request.getAttribute("pitch");
    TimeSlot slot = (TimeSlot) request.getAttribute("slot");
    String date = (String) request.getAttribute("date");
    String error = (String) request.getAttribute("error");
    String message = (String) request.getAttribute("message");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Confirm Booking - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page">
    <h2>Confirm Booking</h2>

    <% if (pitch != null && slot != null) { %>
    <table class="info">
        <tr><td><b>Pitch:</b></td><td><%= pitch.getPitchName() %> (<%= pitch.getPitchType() %>)</td></tr>
        <tr><td><b>Date:</b></td><td><%= date %></td></tr>
        <tr><td><b>Time:</b></td><td><%= slot.getLabel() %></td></tr>
        <tr><td><b>Price:</b></td><td><%= pitch.getPriceText() %> JD (pay at the pitch)</td></tr>
    </table>
    <% } %>

    <% if (message != null) { %>
        <p class="success"><%= message %></p>
        <a class="button" href="booking?action=my">My Bookings</a>
        <a class="button" href="pitches?date=<%= date %>">Back to Pitches</a>
    <% } else { %>
        <% if (error != null) { %>
        <p class="error"><%= error %></p>
        <% } %>

        <% if (pitch != null && slot != null) { %>
        <form method="post" action="booking">
            <input type="hidden" name="action" value="book">
            <input type="hidden" name="pitchId" value="<%= pitch.getPitchId() %>">
            <input type="hidden" name="slotId" value="<%= slot.getSlotId() %>">
            <input type="hidden" name="date" value="<%= date %>">
            <button type="submit">Confirm</button>
            <a class="button" href="pitches?date=<%= date %>">Back</a>
        </form>
        <% } else { %>
        <p class="error">Please choose a free hour from the pitches page.</p>
        <a class="button" href="pitches">Back to Pitches</a>
        <% } %>
    <% } %>
</div>
</body>
</html>
