import java.sql.SQLException;
import java.util.Scanner;

public class HotelManagement {
    private static boolean isValidPassword(String pwd) {
        if (pwd.length() < 8) return false;
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : pwd.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    private static boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            DatabaseManager db = new DatabaseManager();

            // Initial Menu: Register or Login
            while (true) {
                System.out.println("\n=== Hotel Management System ===");
                System.out.println("1. Register New User");
                System.out.println("2. Login");
                System.out.println("3. Admin Login");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");
                int initialChoice = sc.nextInt();
                sc.nextLine();

                if (initialChoice == 1) {
                    System.out.print("Enter username: ");
                    String uname = sc.nextLine();
                    String pwd;
                    do {
                        System.out.print("Enter password (at least 8 chars, with upper, lower, digit, special): ");
                        pwd = sc.nextLine();
                        if (!isValidPassword(pwd)) {
                            System.out.println("❌ Password must be at least 8 characters with uppercase, lowercase, digit, and special character.");
                        }
                    } while (!isValidPassword(pwd));
                    System.out.print("Enter email: ");
                    String email = sc.nextLine();
                    String phone;
                    do {
                        System.out.print("Enter phone number (exactly 10 digits): ");
                        phone = sc.nextLine();
                        if (!isValidPhone(phone)) {
                            System.out.println("❌ Phone number must be exactly 10 digits.");
                        }
                    } while (!isValidPhone(phone));
                    try {
                        db.addUser(uname, pwd, email, phone);
                        System.out.println("✅ Registration successful. Proceeding to login.");
                        // Auto proceed to login
                        initialChoice = 2;
                        continue;
                    } catch (SQLException e) {
                        System.out.println("❌ Error registering user: " + e.getMessage());
                    }
                } else if (initialChoice == 2) {
                    // Login Section
                    System.out.println("=== Login ===");
                    System.out.print("Enter username: ");
                    String username = sc.nextLine();
                    System.out.print("Enter password: ");
                    String password = sc.nextLine();
                    System.out.print("Enter role (user/admin): ");
                    String role = sc.nextLine();

                    // Validate login using database
                    if (!db.validateLogin(username, password, role)) {
                        System.out.println("❌ Invalid credentials.");
                        continue; // Back to initial menu
                    }
                    System.out.println("✅ Login successful as " + role + ".");

                    // Show user info
                    try {
                        String[] userInfo = db.getUserInfo(username);
                        if (userInfo != null) {
                            System.out.println("👤 User Info: Username: " + username + ", Email: " + userInfo[0] + ", Phone: " + userInfo[1]);
                        }
                    } catch (SQLException e) {
                        System.out.println("❌ Error fetching user info: " + e.getMessage());
                    }

                    String currentRole = role;
                    // Proceed to main menu
                    runMainMenu(db, sc, currentRole, username);
                    break; // Exit initial loop after logout
                } else if (initialChoice == 3) {
                    // Admin Login Section
                    System.out.println("======= ADMIN LOGIN =======");
                    System.out.print("Username: ");
                    String username = sc.nextLine();
                    System.out.print("Password: ");
                    String password = sc.nextLine();

                    // Validate as admin
                    if (!db.validateLogin(username, password, "admin")) {
                        System.out.println("❌ Invalid admin credentials.");
                        continue; // Back to initial menu
                    }
                    System.out.println("✅ Admin login successful.");

                    // Show user info
                    try {
                        String[] userInfo = db.getUserInfo(username);
                        if (userInfo != null) {
                            System.out.println("👤 Admin Info: Username: " + username + ", Email: " + userInfo[0] + ", Phone: " + userInfo[1]);
                        }
                    } catch (SQLException e) {
                        System.out.println("❌ Error fetching admin info: " + e.getMessage());
                    }

                    String currentRole = "admin";
                    // Proceed to main menu
                    runMainMenu(db, sc, currentRole, username);
                    break; // Exit initial loop after logout
                } else if (initialChoice == 4) {
                    db.close();
                    System.out.println("👋 Exiting... Goodbye!");
                    return;
                } else {
                    System.out.println("❌ Invalid option.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void runMainMenu(DatabaseManager db, Scanner sc, String currentRole, String username) {
        while (true) {
            System.out.println("\n====== HOTEL MANAGEMENT SYSTEM ======");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. View All Bookings");
            System.out.println("4. Check-Out");
            System.out.println("5. Admin Panel");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    try {
                        db.showAvailableRooms();
                    } catch (SQLException e) {
                        System.out.println("❌ Error showing available rooms: " + e.getMessage());
                    }
                    break;

                case 2:
                    // Show available rooms first
                    try {
                        db.showAvailableRooms();
                    } catch (SQLException e) {
                        System.out.println("❌ Error showing available rooms: " + e.getMessage());
                        break;
                    }
                    System.out.print("Enter room number to book: ");
                    int roomNo = sc.nextInt();
                    int custId;
                    if (currentRole.equalsIgnoreCase("user")) {
                        try {
                            custId = db.getCustomerIdByName(username);
                            if (custId == -1) {
                                System.out.println("❌ Customer not found. Please register first.");
                                break;
                            }
                            System.out.println("Using customer ID: " + custId);
                        } catch (SQLException e) {
                            System.out.println("❌ Error fetching customer ID: " + e.getMessage());
                            break;
                        }
                    } else {
                        System.out.print("Enter customer ID: ");
                        custId = sc.nextInt();
                    }
                    try {
                        db.bookRoom(custId, roomNo);
                    } catch (SQLException e) {
                        System.out.println("❌ Error booking room: " + e.getMessage());
                    }
                    break;

                case 3:
                    try {
                        db.viewAllBookings();
                    } catch (SQLException e) {
                        System.out.println("❌ Error viewing bookings: " + e.getMessage());
                    }
                    break;

                case 4:
                    System.out.print("Enter room number to check out: ");
                    int checkoutRoom = sc.nextInt();
                    try {
                        db.checkOut(checkoutRoom);
                    } catch (SQLException e) {
                        System.out.println("❌ Error checking out: " + e.getMessage());
                    }
                    break;

                case 5:
                    if (currentRole.equalsIgnoreCase("admin")) {
                        runAdminPanel(db, sc);
                    } else {
                        System.out.println("❌ Access denied. Admin only.");
                    }
                    break;

                case 0:
                    System.out.println("👋 Exiting...");
                    return;

                default:
                    System.out.println("❌ Invalid option.");
            }
        }
    }

    private static void runAdminPanel(DatabaseManager db, Scanner sc) {
        while (true) {
            System.out.println("\n======= ADMIN PANEL ========");
            System.out.println("1. Add New Room");
            System.out.println("2. Delete Room");
            System.out.println("3. Update Room Price");
            System.out.println("4. View All Rooms");
            System.out.println("5. View All Bookings");
            System.out.println("6. Search Booking");
            System.out.println("7. Total Hotel Income");
            System.out.println("8. Reset Hotel (Clear All Bookings)");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter room number: ");
                    int roomNum = sc.nextInt();
                    System.out.print("Enter price: ");
                    double price = sc.nextDouble();
                    try {
                        db.addRoom(roomNum, price);
                    } catch (SQLException e) {
                        System.out.println("❌ Error adding room: " + e.getMessage());
                    }
                    break;

                case 2:
                    System.out.print("Enter room number to delete: ");
                    int delRoom = sc.nextInt();
                    try {
                        db.deleteRoom(delRoom);
                    } catch (SQLException e) {
                        System.out.println("❌ Error deleting room: " + e.getMessage());
                    }
                    break;

                case 3:
                    System.out.print("Enter room number: ");
                    int upRoom = sc.nextInt();
                    System.out.print("Enter new price: ");
                    double newPrice = sc.nextDouble();
                    try {
                        db.updateRoomPrice(upRoom, newPrice);
                    } catch (SQLException e) {
                        System.out.println("❌ Error updating price: " + e.getMessage());
                    }
                    break;

                case 4:
                    try {
                        db.showAllRooms();
                    } catch (SQLException e) {
                        System.out.println("❌ Error showing rooms: " + e.getMessage());
                    }
                    break;

                case 5:
                    try {
                        db.viewAllBookings();
                    } catch (SQLException e) {
                        System.out.println("❌ Error viewing bookings: " + e.getMessage());
                    }
                    break;

                case 6:
                    System.out.print("Enter customer name or phone to search: ");
                    String query = sc.nextLine();
                    try {
                        db.searchBooking(query);
                    } catch (SQLException e) {
                        System.out.println("❌ Error searching: " + e.getMessage());
                    }
                    break;

                case 7:
                    try {
                        db.totalIncome();
                    } catch (SQLException e) {
                        System.out.println("❌ Error calculating income: " + e.getMessage());
                    }
                    break;

                case 8:
                    System.out.print("Are you sure? This will clear all bookings (y/n): ");
                    String confirm = sc.nextLine();
                    if (confirm.equalsIgnoreCase("y")) {
                        try {
                            db.resetHotel();
                        } catch (SQLException e) {
                            System.out.println("❌ Error resetting hotel: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Reset cancelled.");
                    }
                    break;

                case 0:
                    System.out.println("👋 Logging out from admin panel...");
                    return;

                default:
                    System.out.println("❌ Invalid option.");
            }
        }
    }
}
