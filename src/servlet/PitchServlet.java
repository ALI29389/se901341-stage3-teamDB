package servlet;

import dao.BookingDAO;
import dao.PitchDAO;
import dao.TimeSlotDAO;
import model.TimeSlot;
import model.User;
import service.PitchService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Tier 2: UI-2 Pitches & Free Hours page (FR-2)
public class PitchServlet extends HttpServlet {

    private PitchService pitchService;

    @Override
    public void init() {
        pitchService = new PitchService(new PitchDAO(), new TimeSlotDAO(), new BookingDAO());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        String dateText = request.getParameter("date");
        String type = request.getParameter("type");
        if (type == null || type.isEmpty()) {
            type = "All";
        }
        request.setAttribute("type", type);

        try {
            LocalDate date = pitchService.readDate(dateText);
            List<TimeSlot> slots = pitchService.getTimeSlots();

            request.setAttribute("date", date.toString());
            request.setAttribute("pitches", pitchService.searchPitches(type));
            request.setAttribute("slots", slots);
            request.setAttribute("booked", pitchService.getBookedHours(date));
            request.setAttribute("pastSlots", pitchService.getPastSlots(date, slots));
        } catch (IllegalArgumentException e) {
            request.setAttribute("date", LocalDate.now().toString());
            request.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            request.setAttribute("date", LocalDate.now().toString());
            request.setAttribute("error", "Database error, check that MySQL is running (" + e.getMessage() + ")");
        }

        request.getRequestDispatcher("/WEB-INF/pages/pitches.jsp").forward(request, response);
    }
}
