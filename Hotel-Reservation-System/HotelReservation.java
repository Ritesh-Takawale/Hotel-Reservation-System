import java.util.Scanner;
import java.time.LocalDateTime;
import java.sql.*;
import java.sql.Timestamp;

public class HotelReservation {

    private static Connection conn;
    private static Scanner scanner = new Scanner(System.in);

    // Database Connection
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/your_database_name",
                    "root",
                    "YourPassword"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nHotel Reservation System");
            System.out.println("1. Reserve a room");
            System.out.println("2. View reservations");
            System.out.println("3. Get room number");
            System.out.println("4. Update reservation");
            System.out.println("5. Delete reservation");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // clear buffer

            switch (choice) {
                case 1 -> reserveRoom();
                case 2 -> viewReservations();
                case 3 -> getRoomNumber();
                case 4 -> updateReservation();
                case 5 -> deleteReservation();
                case 6 -> {
                    System.out.println("Exiting application...");
                    return;
                }
                default -> System.out.println("Invalid option");
            }
        }
    }

    // INSERT
    private static void reserveRoom() {
        try {
            System.out.print("Guest name: ");
            String name = scanner.nextLine();

            System.out.print("Room number: ");
            int room = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Contact number: ");
            String contact = scanner.nextLine();

            System.out.print("Check-in date (YYYY-MM-DD): ");
            String checkIn = scanner.nextLine();

            System.out.print("Check-out date (YYYY-MM-DD): ");
            String checkOut = scanner.nextLine();

            String sql = """
                INSERT INTO reservations
                (guestName, roomNumber, contactNumber, checkInDate, checkOutDate, reservationDateTime)
                VALUES (?, ?, ?, ?, ?, ?)
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, room);
            ps.setString(3, contact);
            ps.setDate(4, Date.valueOf(checkIn));
            ps.setDate(5, Date.valueOf(checkOut));
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));

            ps.executeUpdate();
            System.out.println("Room reserved successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SELECT ALL (SQL TABLE FORMAT)
    private static void viewReservations() {
        try {
            String sql = "SELECT * FROM reservations";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n+-----------------------------------------------------------------------------------------------------+");
            System.out.printf("| %-15s | %-8s | %-15s | %-12s | %-12s | %-22s |\n",
                    "Guest Name", "Room No", "Contact", "Check-In", "Check-Out", "Reserved At");
            System.out.println("+-----------------------------------------------------------------------------------------------------+");

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                System.out.printf("| %-15s | %-8d | %-15s | %-12s | %-12s | %-22s |\n",
                        rs.getString("guestName"),
                        rs.getInt("roomNumber"),
                        rs.getString("contactNumber"),
                        rs.getDate("checkInDate"),
                        rs.getDate("checkOutDate"),
                        rs.getTimestamp("reservationDateTime"));
            }

            if (!hasData) {
                System.out.println("|                                   No reservations found                                   |");
            }

            System.out.println("+-----------------------------------------------------------------------------------------------------+");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SELECT ROOM NUMBER
    private static void getRoomNumber() {
        try {
            System.out.print("Guest name: ");
            String name = scanner.nextLine();

            String sql = "SELECT roomNumber FROM reservations WHERE guestName = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Room number: " + rs.getInt("roomNumber"));
            } else {
                System.out.println("Reservation not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // UPDATE (MENU BASED)
    private static void updateReservation() {
        try {
            System.out.print("Guest name: ");
            String name = scanner.nextLine();

            String checkSql = "SELECT * FROM reservations WHERE guestName = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setString(1, name);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Reservation not found");
                return;
            }

            System.out.println("\nWhat do you want to update?");
            System.out.println("1. Room Number");
            System.out.println("2. Contact Number");
            System.out.println("3. Check-in Date");
            System.out.println("4. Check-out Date");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            PreparedStatement ps;

            switch (choice) {
                case 1 -> {
                    System.out.print("New room number: ");
                    int room = scanner.nextInt();
                    scanner.nextLine();

                    ps = conn.prepareStatement(
                            "UPDATE reservations SET roomNumber = ? WHERE guestName = ?");
                    ps.setInt(1, room);
                    ps.setString(2, name);
                }
                case 2 -> {
                    System.out.print("New contact number: ");
                    String contact = scanner.nextLine();

                    ps = conn.prepareStatement(
                            "UPDATE reservations SET contactNumber = ? WHERE guestName = ?");
                    ps.setString(1, contact);
                    ps.setString(2, name);
                }
                case 3 -> {
                    System.out.print("New check-in date (YYYY-MM-DD): ");
                    String checkIn = scanner.nextLine();

                    ps = conn.prepareStatement(
                            "UPDATE reservations SET checkInDate = ? WHERE guestName = ?");
                    ps.setDate(1, Date.valueOf(checkIn));
                    ps.setString(2, name);
                }
                case 4 -> {
                    System.out.print("New check-out date (YYYY-MM-DD): ");
                    String checkOut = scanner.nextLine();

                    ps = conn.prepareStatement(
                            "UPDATE reservations SET checkOutDate = ? WHERE guestName = ?");
                    ps.setDate(1, Date.valueOf(checkOut));
                    ps.setString(2, name);
                }
                default -> {
                    System.out.println("Invalid choice");
                    return;
                }
            }

            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("Reservation updated successfully");
            else
                System.out.println("Update failed");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    private static void deleteReservation() {
        try {
            System.out.print("Guest name: ");
            String name = scanner.nextLine();

            String sql = "DELETE FROM reservations WHERE guestName = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);

            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("Reservation deleted");
            else
                System.out.println("Reservation not found");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
