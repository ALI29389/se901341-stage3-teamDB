import model.Pitch;
import model.User;
import service.AuthService;

// the same test data as database/schema.sql, but in memory
public class SampleData {

    public FakeUserDAO users = new FakeUserDAO();
    public FakePitchDAO pitches = new FakePitchDAO();
    public FakeTimeSlotDAO slots = new FakeTimeSlotDAO();
    public FakeBookingDAO bookings = new FakeBookingDAO(users, pitches, slots);

    public User admin = new User(1, "Pitch Admin", "admin", AuthService.hash("admin123"), "Admin");
    public User ali = new User(2, "Ali Mohammad", "ali", AuthService.hash("ali123"), "Player");
    public User omar = new User(3, "Omar Khaled", "omar", AuthService.hash("omar123"), "Player");

    public SampleData() {
        users.addUser(admin);
        users.addUser(ali);
        users.addUser(omar);

        pitches.add(new Pitch(0, "Pitch 1", "Outdoor", 30, "Available"));     // id 1
        pitches.add(new Pitch(0, "Pitch 2", "Outdoor", 30, "Available"));     // id 2
        pitches.add(new Pitch(0, "Pitch 3", "Indoor", 35, "Available"));      // id 3
        pitches.add(new Pitch(0, "Pitch 4", "Indoor", 35, "Maintenance"));    // id 4
    }
}
