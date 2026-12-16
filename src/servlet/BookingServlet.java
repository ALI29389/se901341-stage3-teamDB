package servlet;

import dao.BookingDAO;
import dao.PitchDAO;
import dao.TimeSlotDAO;
import model.Booking;
import model.Pitch;
import model.TimeSlot;
import model.User;
import service.BookingService;
import service.PitchService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Tier 2: UI-3 Confirm Booking (FR-3) and UI-4 My Bookings (FR-4)
public class BookingServlet extends HttpServlet {

    private BookingService bookingService;
    private PitchService pitchService;

    @Override
    public void init() {
        PitchDAO pitchDAO = new PitchDAO();
        TimeSlotDAO timeSlotDAO = new TimeSlotDAO();
        BookingDAO bookingDAO = new BookingDAO();
        bookingService = new BookingService(bookingDAO, pitchDAO, timeSlotDAO);
        pitchService = new PitchService(pitchDAO, timeSlotDAO, bookingDAO);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");
        if ("confirm".equals(action)) {
            showConfirmPage(request, response);
        } else if ("modify".equals(action)) {
            showModifyPage(request, response, user, toInt(request.getParameter("id")));
        } else {
            showMyBookings(request, response, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");
        if ("book".equals(action)) {
            book(request, response, user);
        } else if ("cancel".equals(action)) {
            cancel(request, response, user);
        } else if ("modify".equals(action)) {
            modify(request, response, user);
        } else {
            showMyBookings(request, response, user);
        }
    }

    // FR-3: the player pressed Confirm
    private void book(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        int pitchId = toInt(request.getParameter("pitchId"));
        int slotId = toInt(request.getParameter("slotId"));
        LocalDate date = toDate(request.getParameter("date"));
        try {
            int bookingNo = bookingService.bookPitch(user, pitchId, slotId, date);
            request.setAttribute("message", "Booking confirmed. Booking No. " + bookingNo);
        } catch (IllegalArgumentException | SecurityException e) {
            request.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
        }
        showConfirmPage(request, response);
    }

    // FR-4: cancel
    private void cancel(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        try {
            bookingService.cancelBooking(user, toInt(request.getParameter("id")));
            request.setAttribute("message", "The booking was cancelled");
        } catch (IllegalArgumentException | SecurityException e) {
            request.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
        }
        showMyBookings(request, response, user);
    }

    // FR-4: modify (new day or new hour)
    private void modify(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        int bookingId = toInt(request.getParameter("id"));
        int newSlotId = toInt(request.getParameter("slotId"));
        LocalDate newDate = toDate(request.getParameter("date"));
        try {
            bookingService.modifyBooking(user, bookingId, newDate, newSlotId);
            request.setAttribute("message", "The booking was modified");
            showMyBookings(request, response, user);
        } catch (IllegalArgumentException | SecurityException e) {
            request.setAttribute("error", e.getMessage());
            showModifyPage(request, response, user, bookingId);
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
            showModifyPage(request, response, user, bookingId);
        }
    }

    private void showConfirmPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Pitch pitch = pitchService.getPitch(toInt(request.getParameter("pitchId")));
            TimeSlot slot = pitchService.getTimeSlot(toInt(request.getParameter("slotId")));
            request.setAttribute("pitch", pitch);
            request.setAttribute("slot", slot);
            request.setAttribute("date", request.getParameter("date"));
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/pages/confirm.jsp").forward(request, response);
    }

    private void showMyBookings(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        try {
            request.setAttribute("bookings", bookingService.getMyBookings(user));
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/pages/mybookings.jsp").forward(request, response);
    }

    private void showModifyPage(HttpServletRequest request, HttpServletResponse response, User user, int bookingId)
            throws ServletException, IOException {
        try {
            Booking booking = bookingService.getBookingDetails(user, bookingId);
            request.setAttribute("booking", booking);
            request.setAttribute("slots", pitchService.getTimeSlots());
        } catch (IllegalArgumentException | SecurityException e) {
            request.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/pages/modify.jsp").forward(request, response);
    }

    private int toInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private LocalDate toDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }
}
