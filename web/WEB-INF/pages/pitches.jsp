<%@ page contentType="text/html; charset=UTF-8" import="java.util.*, model.*" %>
<%-- UI-2: Pitches & Free Hours (FR-2) --%>
<%
    List<Pitch> pitches = (List<Pitch>) request.getAttribute("pitches");
    List<TimeSlot> slots = (List<TimeSlot>) request.getAttribute("slots");
    Set<String> booked = (Set<String>) request.getAttribute("booked");
    Set<Integer> pastSlots = (Set<Integer>) request.getAttribute("pastSlots");
    String date = (String) request.getAttribute("date");
    String type = (String) request.getAttribute("type");
    String error = (String) request.getAttribute("error");
    User user = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Pitches - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page">
    <h2>Pitches &amp; Free Hours</h2>

    <form method="get" action="pitches">
        Date <input type="date" name="date" value="<%= date %>">
        &nbsp; Type
        <select name="type">
            <option <%= "All".equals(type) ? "selected" : "" %>>All</option>
            <option <%= "Indoor".equals(type) ? "selected" : "" %>>Indoor</option>
            <option <%= "Outdoor".equals(type) ? "selected" : "" %>>Outdoor</option>
        </select>
        <button type="submit">Search</button>
    </form>

    <% if (error != null) { %>
    <p class="error"><%= error %></p>
    <% } %>

    <% if (pitches != null && slots != null) { %>
        <% if (pitches.isEmpty()) { %>
        <p>No pitches found.</p>
        <% } else { %>
        <table class="grid">
            <tr>
                <th>Time</th>
                <% for (Pitch p : pitches) { %>
                <th><%= p.getPitchName() %><br><small><%= p.getPitchType() %> - <%= p.getPriceText() %> JD</small></th>
                <% } %>
            </tr>
            <% for (TimeSlot s : slots) { %>
            <tr>
                <td class="time"><%= s.getStartLabel() %></td>
                <% for (Pitch p : pitches) {
                       String key = p.getPitchId() + "-" + s.getSlotId();
                       if (booked.contains(key)) { %>
                <td class="booked">Booked</td>
                <%     } else if (pastSlots.contains(s.getSlotId())) { %>
                <td class="past">-</td>
                <%     } else if (user.isAdmin()) { %>
                <td class="free">Free</td>
                <%     } else { %>
                <td class="free"><a href="booking?action=confirm&pitchId=<%= p.getPitchId() %>&slotId=<%= s.getSlotId() %>&date=<%= date %>">Book</a></td>
                <%     }
                   } %>
            </tr>
            <% } %>
        </table>
        <p class="note">White = free (click Book) &nbsp;|&nbsp; Gray = booked</p>
        <% } %>
    <% } %>
</div>
</body>
</html>
