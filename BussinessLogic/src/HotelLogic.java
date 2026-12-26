
import java.sql.*;

public class HotelLogic {

    // 1. LOGIN SCREEN
    // PreparedStatement

    public static boolean checkLogin(String username, String password) {

        String sql = "SELECT * FROM staff WHERE username=? AND password=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // 2. GUEST REGISTRATION
    // PreparedStatement

    public static void addGuest(String name, String email,
                                String phone, String proof, int count, String fileName) {

        String sql = "INSERT INTO guests "
                + "(name,email,phone,id_proof_type,guest_count,id_file_name) "
                + "VALUES(?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, phone);
            pst.setString(4, proof);
            pst.setInt(5, count);
            pst.setString(6, fileName);

            pst.executeUpdate();

            System.out.println("Guest Registered Successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Display Guests
    // Normal Statement

    public static void displayGuests() {

        String sql = "SELECT * FROM guests";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println("Guest ID: " + rs.getInt("guest_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Phone: " + rs.getString("phone"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // 3. ROOM ENTRY
    // PreparedStatement

    public static void addRoom(String roomNo, String type, int floor,
                               int capacity, double tariff, String amenities) {

        String sql = "INSERT INTO rooms "
                + "(room_no,room_type,floor,capacity,tariff,amenities,status) "
                + "VALUES(?,?,?,?,?,?,'Available')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, roomNo);
            pst.setString(2, type);
            pst.setInt(3, floor);
            pst.setInt(4, capacity);
            pst.setDouble(5, tariff);
            pst.setString(6, amenities);

            pst.executeUpdate();

            System.out.println("Room Added Successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Display Rooms
    // Normal Statement

    public static void displayRooms() {

        String sql = "SELECT * FROM rooms";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println("Room Number: " + rs.getString("room_no"));
                System.out.println("Room Type: " + rs.getString("room_type"));
                System.out.println("Floor: " + rs.getInt("floor"));
                System.out.println("Tariff: " + rs.getDouble("tariff"));
                System.out.println("Status: " + rs.getString("status"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // 4. STAY SCHEDULE
    // Display Guests and Available Rooms
    // Normal Statement

    public static void displayAvailableRooms() {

        String sql = "SELECT * FROM rooms WHERE status='Available'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println("Room: " + rs.getString("room_no"));
                System.out.println("Type: " + rs.getString("room_type"));
                System.out.println("Tariff: " + rs.getDouble("tariff"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Create Booking
    // PreparedStatement

    public static void addBooking(int guestId, String roomNo,
                                  Date checkIn, Date checkOut, int nights, double bill) {

        String sql = "INSERT INTO bookings "
                + "(guest_id,room_no,check_in,check_out,nights,total_bill,status) "
                + "VALUES(?,?,?,?,?,?,'Checked-In')";

        Connection con = null;

        try {

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String roomCheck = "SELECT status FROM rooms WHERE room_no=?";

            try (PreparedStatement check = con.prepareStatement(roomCheck)) {

                check.setString(1, roomNo);

                ResultSet rs = check.executeQuery();

                if (!rs.next() || !rs.getString("status").equals("Available")) {
                    throw new SQLException("Room is not available!");
                }
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, guestId);
                pst.setString(2, roomNo);
                pst.setDate(3, checkIn);
                pst.setDate(4, checkOut);
                pst.setInt(5, nights);
                pst.setDouble(6, bill);

                pst.executeUpdate();
            }

            try (PreparedStatement pst = con.prepareStatement(
                    "UPDATE rooms SET status='Occupied' WHERE room_no=?")) {

                pst.setString(1, roomNo);
                pst.executeUpdate();
            }

            con.commit();

            System.out.println("Booking Created Successfully!");

        } catch (SQLException e) {

            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    // 5. CHECKED-IN GUESTS BILLING
    // Normal Statement

    public static void displayCheckedInGuests() {

        String sql = "SELECT b.booking_id,g.name,r.room_no,"
                + "b.check_in,b.check_out,b.nights,b.total_bill "
                + "FROM bookings b "
                + "JOIN guests g ON b.guest_id=g.guest_id "
                + "JOIN rooms r ON b.room_no=r.room_no "
                + "WHERE b.status='Checked-In'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println("Booking ID: " + rs.getInt("booking_id"));
                System.out.println("Guest: " + rs.getString("name"));
                System.out.println("Room: " + rs.getString("room_no"));
                System.out.println("Nights: " + rs.getInt("nights"));
                System.out.println("Bill: " + rs.getDouble("total_bill"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Checkout
    // PreparedStatement

    public static void checkoutBooking(int bookingId) {

        String sql = "UPDATE bookings SET status='Checked-Out' "
                + "WHERE booking_id=? AND status='Checked-In'";

        Connection con = null;

        try {

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String roomQuery =
                    "SELECT room_no FROM bookings WHERE booking_id=? "
                            + "AND status='Checked-In' FOR UPDATE";

            String roomNo = null;

            try (PreparedStatement pst = con.prepareStatement(roomQuery)) {

                pst.setInt(1, bookingId);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    roomNo = rs.getString("room_no");
                } else {
                    throw new SQLException("Active booking not found!");
                }
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, bookingId);
                pst.executeUpdate();
            }

            try (PreparedStatement pst = con.prepareStatement(
                    "UPDATE rooms SET status='Available' WHERE room_no=?")) {

                pst.setString(1, roomNo);
                pst.executeUpdate();
            }

            con.commit();

            System.out.println("Checkout Successful!");

        } catch (SQLException e) {

            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    // 6. DASHBOARD
    // Normal Statement

    public static void displayDashboard() {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM rooms) AS totalRooms, "
                + "(SELECT COUNT(*) FROM rooms WHERE status='Available') AS availableRooms, "
                + "(SELECT COUNT(*) FROM rooms WHERE status='Occupied') AS occupiedRooms, "
                + "(SELECT COUNT(*) FROM bookings WHERE status='Checked-Out') AS checkouts";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {

                System.out.println("Total Rooms: " + rs.getInt("totalRooms"));
                System.out.println("Available Rooms: " + rs.getInt("availableRooms"));
                System.out.println("Occupied Rooms: " + rs.getInt("occupiedRooms"));
                System.out.println("Total Checkouts: " + rs.getInt("checkouts"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
