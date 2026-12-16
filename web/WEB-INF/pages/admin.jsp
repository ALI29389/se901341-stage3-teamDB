<%@ page contentType="text/html; charset=UTF-8" import="java.util.*, model.*" %>
<%-- UI-5: Admin page, manage pitches and bookings report (FR-5) --%>
<%
    List<Pitch> pitches = (List<Pitch>) request.getAttribute("pitches");
    List<Booking> report = (List<Booking>) request.getAttribute("report");
    Pitch editPitch = (Pitch) request.getAttribute("editPitch");
    String reportDate = (String) request.getAttribute("reportDate");
    Integer confirmedCount = (Integer) request.getAttribute("confirmedCount");
    Integer cancelledCount = (Integer) request.getAttribute("cancelledCount");
    Double income = (Double) request.getAttribute("income");
    String error = (String) request.getAttribute("error");
    String message = (String) request.getAttribute("message");

    // values of the Add / Edit form
    String fName = "";
    String fType = "Outdoor";
    String fPrice = "";
    String fStatus = "Available";
    if (editPitch != null) {
        fName = editPitch.getPitchName();
        fType = editPitch.getPitchType();
        fPrice = editPitch.getPriceText();
        fStatus = editPitch.getStatus();
    }
    if (request.getAttribute("formName") != null) {
        fName = (String) request.getAttribute("formName");
        fType = (String) request.getAttribute("formType");
        fPrice = (String) request.getAttribute("formPrice");
        fStatus = (String) request.getAttribute("formStatus");
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin Page - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page">
    <h2>Admin Page</h2>

    <% if (message != null) { %>
    <p class="success"><%= message %></p>
    <% } %>
    <% if (error != null) { %>
    <p class="error"><%= error %></p>
    <% } %>

    <h3>Pitches</h3>
    <table>
        <tr>
            <th>No.</th>
            <th>Name</th>
            <th>Type</th>
            <th>Price</th>
            <th>Status</th>
            <th>Action</th>
        </tr>
        <% for (Pitch p : pitches) { %>
        <tr>
            <td><%= p.getPitchId() %></td>
            <td><%= p.getPitchName() %></td>
            <td><%= p.getPitchType() %></td>
            <td><%= p.getPriceText() %> JD</td>
            <td><%= p.getStatus() %></td>
            <td>
                <a class="button" href="admin?action=edit&id=<%= p.getPitchId() %>&date=<%= reportDate %>">Edit</a>
                <form method="post" action="admin" class="inline" onsubmit="return confirm('Delete this pitch?');">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="<%= p.getPitchId() %>">
                    <input type="hidden" name="date" value="<%= reportDate %>">
                    <button type="submit" class="red">Delete</button>
                </form>
            </td>
        </tr>
        <% } %>
    </table>

    <h3><%= editPitch == null ? "Add Pitch" : "Edit Pitch No. " + editPitch.getPitchId() %></h3>
    <form method="post" action="admin">
        <input type="hidden" name="action" value="<%= editPitch == null ? "add" : "update" %>">
        <% if (editPitch != null) { %>
        <input type="hidden" name="id" value="<%= editPitch.getPitchId() %>">
        <% } %>
        <input type="hidden" name="date" value="<%= reportDate %>">

        Name <input type="text" name="name" value="<%= fName %>" style="width: 120px">
        Type
        <select name="type">
            <option <%= "Outdoor".equals(fType) ? "selected" : "" %>>Outdoor</option>
            <option <%= "Indoor".equals(fType) ? "selected" : "" %>>Indoor</option>
        </select>
        Price <input type="text" name="price" value="<%= fPrice %>" style="width: 60px"> JD
        Status
        <select name="status">
            <option <%= "Available".equals(fStatus) ? "selected" : "" %>>Available</option>
            <option <%= "Maintenance".equals(fStatus) ? "selected" : "" %>>Maintenance</option>
        </select>
        <button type="submit">Save</button>
        <% if (editPitch != null) { %>
        <a class="button" href="admin?date=<%= reportDate %>">Back</a>
        <% } %>
    </form>

    <h3>Bookings Report</h3>
    <form method="get" action="admin">
        Date <input type="date" name="date" value="<%= reportDate %>">
        <button type="submit">Show</button>
    </form>

    <% if (report.isEmpty()) { %>
    <p>No bookings on this day.</p>
    <% } else { %>
    <table>
        <tr>
            <th>No.</th>
            <th>Player</th>
            <th>Pitch</th>
            <th>Time</th>
            <th>Status</th>
            <th>Action</th>
        </tr>
        <% for (Booking b : report) { %>
        <tr>
            <td><%= b.getBookingId() %></td>
            <td><%= b.getPlayerName() %></td>
            <td><%= b.getPitchName() %></td>
            <td><%= b.getTimeLabel() %></td>
            <td><%= b.getStatus() %></td>
            <td>
                <% if (b.isConfirmed()) { %>
                <form method="post" action="admin" class="inline" onsubmit="return confirm('Cancel this booking?');">
                    <input type="hidden" name="action" value="cancelBooking">
                    <input type="hidden" name="id" value="<%= b.getBookingId() %>">
                    <input type="hidden" name="date" value="<%= reportDate %>">
                    <button type="submit" class="red">Cancel</button>
                </form>
                <% } else { %>
                -
                <% } %>
            </td>
        </tr>
        <% } %>
    </table>
    <% } %>

    <p class="summary">
        Confirmed: <b><%= confirmedCount %></b> &nbsp;|&nbsp;
        Cancelled: <b><%= cancelledCount %></b> &nbsp;|&nbsp;
        Income: <b><%= String.format("%.2f", income) %> JD</b>
    </p>
</div>
</body>
</html>
