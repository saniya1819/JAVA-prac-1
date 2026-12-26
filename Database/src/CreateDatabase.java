import java.sql.*;

public class CreateDatabase {

    static void createTables(Connection con) throws SQLException {

        Statement st = con.createStatement();

        // Login screen
        st.execute("CREATE TABLE IF NOT EXISTS staff ("
                + "username VARCHAR(50) PRIMARY KEY, "
                + "password VARCHAR(100) NOT NULL)");

        // Guest Registration screen
        st.execute("CREATE TABLE IF NOT EXISTS guests ("
                + "guest_id INTEGER PRIMARY KEY AUTO_INCREMENT, "
                + "name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100), "
                + "phone VARCHAR(15), "
                + "id_proof_type VARCHAR(50), "
                + "guest_count INTEGER, "
                + "id_file_name VARCHAR(255))");

        // Room Entry screen
        st.execute("CREATE TABLE IF NOT EXISTS rooms ("
                + "room_no VARCHAR(20) PRIMARY KEY, "
                + "room_type VARCHAR(50) NOT NULL, "
                + "floor INTEGER, "
                + "capacity INTEGER, "
                + "tariff DECIMAL(10,2), "
                + "amenities TEXT, "
                + "status VARCHAR(30) DEFAULT 'Available')");

        // Stay Schedule and Checked-In Guests Billing screens
        st.execute("CREATE TABLE IF NOT EXISTS bookings ("
                + "booking_id INTEGER PRIMARY KEY AUTO_INCREMENT, "
                + "guest_id INTEGER NOT NULL, "
                + "room_no VARCHAR(20) NOT NULL, "
                + "check_in DATE NOT NULL, "
                + "check_out DATE NOT NULL, "
                + "nights INTEGER NOT NULL, "
                + "total_bill DECIMAL(10,2), "
                + "status VARCHAR(30) DEFAULT 'Checked-In', "
                + "FOREIGN KEY (guest_id) REFERENCES guests(guest_id), "
                + "FOREIGN KEY (room_no) REFERENCES rooms(room_no))");

        // Default login record
        st.execute("INSERT IGNORE INTO staff "
                + "(username, password) "
                + "VALUES ('reception', 'admin')");

        st.close();
    }

    // Run this file to create the database tables
    public static void main(String[] args) {

        try {
            Connection con = DBConnection.getConnection();

            createTables(con);

            System.out.println(
                    "Database and all tables created successfully"
            );

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}