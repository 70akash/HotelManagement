import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private Connection conn;

    public DatabaseManager() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver"); 
        conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hotel", "root", "Akash 1234"); 

        // Setup database tables if not exist
        setupDatabase();
    }

    private void setupDatabase() throws SQLException {
        Statement stmt = conn.createStatement();

        // Create users table
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "username VARCHAR(50) UNIQUE NOT NULL," +
            "password VARCHAR(255) NOT NULL," +
            "email VARCHAR(100) UNIQUE NOT NULL," +
            "phone VARCHAR(10) NOT NULL" +
        ")");

        // Create customers table
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS customers (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "name VARCHAR(100) NOT NULL," +
            "phone VARCHAR(10) NOT NULL" +
        ")");

        // Create rooms table
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS rooms (" +
            "room_number INT PRIMARY KEY," +
            "is_booked TINYINT(1) DEFAULT 0," +
            "cust_id INT," +
            "price DECIMAL(10,2) DEFAULT 100.00," +
            "FOREIGN KEY (cust_id) REFERENCES customers(id)" +
        ")");

        // Add price column if not exists (for existing tables)
        try {
            stmt.executeUpdate("ALTER TABLE rooms ADD COLUMN IF NOT EXISTS price DECIMAL(10,2) DEFAULT 100.00");
        } catch (SQLException e) {
            // Ignore if column already exists or not supported
        }

        // Create admins table
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS admins (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "username VARCHAR(50) UNIQUE NOT NULL," +
            "password VARCHAR(255) NOT NULL" +
        ")");

        // Create bookings table
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bookings (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "customer_id INT," +
            "room_number INT," +
            "booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY (customer_id) REFERENCES customers(id)," +
            "FOREIGN KEY (room_number) REFERENCES rooms(room_number)" +
        ")");

        System.out.println("✅ Database setup complete.");
    }

    public void addCustomer(String name, String phone) throws SQLException {
        String sql = "INSERT INTO customers (name, phone) VALUES (?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.setString(2, phone);
        stmt.executeUpdate();
        System.out.println("✅ Customer added successfully.");
    }

    public void bookRoom(int customerId, int roomNumber) throws SQLException {
        String checkSql = "SELECT * FROM rooms WHERE room_number = ? AND is_booked = 0";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, roomNumber);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            String updateSql = "UPDATE rooms SET is_booked = 1, cust_id = ? WHERE room_number = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, customerId);
            updateStmt.setInt(2, roomNumber);
            updateStmt.executeUpdate();

            // Insert into bookings
            String bookSql = "INSERT INTO bookings (customer_id, room_number) VALUES (?, ?)";
            PreparedStatement bookStmt = conn.prepareStatement(bookSql);
            bookStmt.setInt(1, customerId);
            bookStmt.setInt(2, roomNumber);
            bookStmt.executeUpdate();

            System.out.println("✅ Room booked successfully.");
        } else {
            System.out.println("❌ Room is not available.");
        }
    }

    public void checkOut(int roomNumber) throws SQLException {
        String sql = "UPDATE rooms SET is_booked = 0, cust_id = NULL WHERE room_number = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, roomNumber);
        int rows = stmt.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Room checked out successfully.");
        } else {
            System.out.println("❌ Invalid room number.");
        }
    }

    public void showAvailableRooms() throws SQLException {
        String sql = "SELECT room_number, price FROM rooms WHERE is_booked = 0";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("🏨 Available Rooms:");
        boolean anyAvailable = false;
        while (rs.next()) {
            anyAvailable = true;
            int roomNum = rs.getInt("room_number");
            double price = rs.getDouble("price");
            System.out.println(" - Room " + roomNum + " | Price: $" + price);
        }

        if (!anyAvailable) {
            System.out.println("❌ No available rooms.");
        }
    }

    public void addUser(String username, String password, String email, String phone) throws SQLException {
        String sql = "INSERT INTO users (username, password, email, phone) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.setString(3, email);
        stmt.setString(4, phone);
        stmt.executeUpdate();

        // Also add to customers table
        String custSql = "INSERT INTO customers (name, phone) VALUES (?, ?)";
        PreparedStatement custStmt = conn.prepareStatement(custSql);
        custStmt.setString(1, username); // Use username as customer name
        custStmt.setString(2, phone);
        custStmt.executeUpdate();

        System.out.println("✅ User added successfully.");
    }

    public String[] getUserInfo(String username) throws SQLException {
        String sql = "SELECT email, phone FROM users WHERE username = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new String[]{rs.getString("email"), rs.getString("phone")};
        }
        return null;
    }

    public int getCustomerIdByName(String name) throws SQLException {
        String sql = "SELECT id FROM customers WHERE name = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("id");
        }
        return -1; // Not found
    }
    public void showAllRooms() throws SQLException {
        String sql = "SELECT room_number, is_booked, price FROM rooms";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        System.out.println("🏨 All Rooms:");
        while (rs.next()) {
            int roomNum = rs.getInt("room_number");
            boolean booked = rs.getInt("is_booked") == 1;
            double price = rs.getDouble("price");
            String status = booked ? "Booked" : "Available";
            System.out.println(" - Room " + roomNum + ": " + status + " | Price: $" + price);
        }
    }

    public void addRoom(int roomNumber, double price) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, price) VALUES (?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, roomNumber);
        stmt.setDouble(2, price);
        stmt.executeUpdate();
        System.out.println("✅ Room " + roomNumber + " added successfully.");
    }

    public void deleteRoom(int roomNumber) throws SQLException {
        String sql = "DELETE FROM rooms WHERE room_number = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, roomNumber);
        int rows = stmt.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Room " + roomNumber + " deleted successfully.");
        } else {
            System.out.println("❌ Room not found.");
        }
    }

    public void updateRoomPrice(int roomNumber, double price) throws SQLException {
        String sql = "UPDATE rooms SET price = ? WHERE room_number = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setDouble(1, price);
        stmt.setInt(2, roomNumber);
        int rows = stmt.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Room " + roomNumber + " price updated to $" + price);
        } else {
            System.out.println("❌ Room not found.");
        }
    }

    public void viewAllBookings() throws SQLException {
        String sql = "SELECT r.room_number, c.name, c.phone, r.price FROM rooms r JOIN customers c ON r.cust_id = c.id WHERE r.is_booked = 1";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        System.out.println("📅 All Bookings:");
        boolean hasBookings = false;
        while (rs.next()) {
            hasBookings = true;
            int roomNum = rs.getInt("room_number");
            String name = rs.getString("name");
            String phone = rs.getString("phone");
            double price = rs.getDouble("price");
            System.out.println(" - Room " + roomNum + ": " + name + " (" + phone + ") | Price: $" + price);
        }
        if (!hasBookings) {
            System.out.println("❌ No bookings found.");
        }
    }

    public void searchBooking(String query) throws SQLException {
        String sql = "SELECT r.room_number, c.name, c.phone, r.price FROM rooms r JOIN customers c ON r.cust_id = c.id WHERE r.is_booked = 1 AND (c.name LIKE ? OR c.phone LIKE ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, "%" + query + "%");
        stmt.setString(2, "%" + query + "%");
        ResultSet rs = stmt.executeQuery();
        System.out.println("🔍 Search Results for '" + query + "':");
        boolean found = false;
        while (rs.next()) {
            found = true;
            int roomNum = rs.getInt("room_number");
            String name = rs.getString("name");
            String phone = rs.getString("phone");
            double price = rs.getDouble("price");
            System.out.println(" - Room " + roomNum + ": " + name + " (" + phone + ") | Price: $" + price);
        }
        if (!found) {
            System.out.println("❌ No matching bookings found.");
        }
    }

    public void totalIncome() throws SQLException {
        String sql = "SELECT SUM(price) AS total FROM rooms WHERE is_booked = 1";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        if (rs.next()) {
            double total = rs.getDouble("total");
            System.out.println("💰 Total Hotel Income: $" + total);
        } else {
            System.out.println("💰 Total Hotel Income: $0.00");
        }
    }

    public void resetHotel() throws SQLException {
        String sql = "UPDATE rooms SET is_booked = 0, cust_id = NULL";
        Statement stmt = conn.createStatement();
        stmt.executeUpdate(sql);
        System.out.println("🔄 Hotel reset: All bookings cleared.");
    }
    public void showUsers() throws SQLException {
        String sql = "SELECT username, email, phone FROM users";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        System.out.println("👥 Registered Users:");
        boolean hasUsers = false;
        while (rs.next()) {
            hasUsers = true;
            System.out.println(" - Username: " + rs.getString("username") + ", Email: " + rs.getString("email") + ", Phone: " + rs.getString("phone"));
        }
        if (!hasUsers) {
            System.out.println("❌ No users found.");
        }
    }
    public boolean validateLogin(String username, String password, String role) throws SQLException {
        String sql;
        if (role.equalsIgnoreCase("admin")) {
            sql = "SELECT * FROM admins WHERE username = ? AND password = ?";
        } else {
            sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        }
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.setString(2, password);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    }
    public void close() throws SQLException {
        if (conn != null) {
            conn.close();
        }
    }
}
