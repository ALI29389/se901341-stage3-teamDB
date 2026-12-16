<%@ page contentType="text/html; charset=UTF-8" %>
<%-- NFR-3: a player tried to open the admin page --%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Access Denied - Pitch Booking</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<%@ include file="nav.jspf" %>

<div class="page small">
    <h2>Access Denied</h2>
    <p class="error">This page is for the Admin only.</p>
    <a class="button" href="pitches">Back to Pitches</a>
</div>
</body>
</html>
