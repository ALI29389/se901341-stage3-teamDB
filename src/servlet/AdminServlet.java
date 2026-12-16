package servlet;

import dao.BookingDAO;
import dao.PitchDAO;
import dao.TimeSlotDAO;
import model.Booking;
import model.Pitch;
import model.User;
import service.AdminService;
import service.BookingService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Tier 2: UI-5 Admin page (FR-5)
public class AdminServlet extends HttpServlet {

    private AdminService adminService;
    private BookingService bookingService;

    @Override
    public void init() {
        PitchDAO pitchDAO = new PitchDAO();
        BookingDAO bookingDAO = new BookingDAO();
        adminService = new AdminService(pitchDAO, bookingDAO);
        bookingService = new BookingService(bookingDAO, pitchDAO, new TimeSlotDAO());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = checkAdmin(request, response);
        if (user == null) {
            return;
        }

        if ("edit".equals(request.getParameter("action"))) {
            try {
                request.setAttribute("editPitch", adminService.getPitch(user, toInt(request.getParameter("id"))));
            } catch (IllegalArgumentException e) {
                request.setAttribute("error", e.getMessage());
            } catch (SQLException e) {
                request.setAttribute("error", "Database error: " + e.getMessage());
            }
        }
        showPage(request, response, user);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = checkAdmin(request, response);
        if (user == null) {
            return;
        }

        String action = request.getParameter("action");
        String name = request.getParameter("name");
        String type = request.getParameter("type");
        String price = request.getParameter("price");
        String status = request.getParameter("status");
        int id = toInt(request.getParameter("id"));

        try {
            if ("add".equals(action)) {
                adminService.addPitch(user, name, type, price, status);
                request.setAttribute("message", "The pitch was added");
            } else if ("update".equals(action)) {
                adminService.updatePitch(user, id, name, type, price, status);
                request.setAttribute("message", "The pitch was updated");
            } else if ("delete".equals(action)) {
                adminService.deletePitch(user, id);
                request.setAttribute("message", "The pitch was deleted");
            } else if ("cancelBooking".equals(action)) {
                bookingService.cancelBooking(user, id);
                request.setAttribute("message", "Booking No. " + id + " was cancelled");
            }
        } catch (IllegalArgumentException | SecurityException e) {
            request.setAttribute("error", e.getMessage());
            // keep what the admin typed in the form, so he doesn't type it again
            if ("add".equals(action) || "update".equals(action)) {
                request.setAttribute("formName", name);
                request.setAttribute("formType", type);
                request.setAttribute("formPrice", price);
                request.setAttribute("formStatus", status);
            }
            if ("update".equals(action)) {
                request.setAttribute("editPitch", new Pitch(id, name, type, 0, status));
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
        }
        showPage(request, response, user);
    }

    // shows the pitches table and the bookings report of the chosen day
    private void showPage(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        LocalDate date = LocalDate.now();
        String dateText = request.getParameter("date");
        if (dateText != null && !dateText.isEmpty()) {
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException e) {
                request.setAttribute("error", "Please choose a correct date");
            }
        }

        List<Pitch> pitches = new ArrayList<>();
        List<Booking> report = new ArrayList<>();
        try {
            pitches = adminService.getAllPitches(user);
            report = adminService.getReport(user, date);
        } catch (SQLException e) {
            request.setAttribute("error", "Database error, check that MySQL is running (" + e.getMessage() + ")");
        }

        request.setAttribute("pitches", pitches);
        request.setAttribute("report", report);
        request.setAttribute("reportDate", date.toString());
        request.setAttribute("confirmedCount", AdminService.countStatus(report, "Confirmed"));
        request.setAttribute("cancelledCount", AdminService.countStatus(report, "Cancelled"));
        request.setAttribute("income", AdminService.totalIncome(report));
        request.getRequestDispatcher("/WEB-INF/pages/admin.jsp").forward(request, response);
    }

    // NFR-3: a player can't open the admin page
    private User checkAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return null;
        }
        if (!user.isAdmin()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/pages/denied.jsp").forward(request, response);
            return null;
        }
        return user;
    }

    private int toInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
