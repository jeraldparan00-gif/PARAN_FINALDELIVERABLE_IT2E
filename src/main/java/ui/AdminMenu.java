package ui;

import dao.ActivityLogDao;
import dao.PetGroomingDao;
import dao.UserDao;
import model.ActivityLog;
import model.User;

import java.util.List;
import java.util.Scanner;

/** Administrator tools for managing registered users. */
public final class AdminMenu {
    private final UserDao userDao;
    private final ActivityLogDao logDao;
    private final Scanner scanner;
    private final User currentAdmin;

    public AdminMenu(UserDao userDao, ActivityLogDao logDao, Scanner scanner, User currentAdmin) {
        this.userDao = userDao;
        this.logDao = logDao;
        this.scanner = scanner;
        this.currentAdmin = currentAdmin;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View All System Users");
            System.out.println("2. View Pending Registrations");
            System.out.println("3. Approve User Account");
            System.out.println("4. Update User Role and Status");
            System.out.println("5. View Activity Logs");
            System.out.println("6. Monthly Appointment and Revenue Report");
            System.out.println("7. Logout");
            int choice = readIntInput("Choose (0 to cancel): ");
            switch (choice) {
                case 0, 7 -> running = false;
                case 1 -> printUsers(userDao.getAllUsers());
                case 2 -> printUsers(userDao.getPendingUsers());
                case 3 -> approveUser();
                case 4 -> updateUserRoleAndStatus();
                case 5 -> printLogs(logDao.findRecent(50));
                case 6 -> { System.out.print("Report month (YYYY-MM): "); String month = scanner.nextLine().trim(); new PetGroomingDao().monthlyReport(month).forEach(System.out::println); logDao.log(currentAdmin.id(), currentAdmin.username(), "REPORT_VIEWED", "Monthly report " + month); }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("Logged out successfully.");
        logDao.log(currentAdmin.id(), currentAdmin.username(), "LOGOUT", "Logged out");
    }

    private void updateUserRoleAndStatus() {
        List<User> users = userDao.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("There are no registered users.");
            return;
        }
        System.out.println("\nAll system users:");
        printUsers(users);

        int targetUserId = readIntInput("Enter target User ID (0 to cancel): ");
        if (targetUserId == 0) {
            System.out.println("Update cancelled.");
            return;
        }

        User target = users.stream().filter(user -> user.id() == targetUserId).findFirst().orElse(null);
        if (target == null) {
            System.out.println("User ID not found. Update cancelled.");
            return;
        }
        if (currentAdmin != null && targetUserId == currentAdmin.id()) {
            System.out.println("WARNING: Modifying the currently active admin account is restricted.");
            logDao.log(currentAdmin.id(), currentAdmin.username(), "UPDATE_BLOCKED",
                    "Tried to modify own admin account (ID " + targetUserId + ")");
            return;
        }

        String role = readValidRole();
        if (role == null) {
            System.out.println("Update cancelled.");
            return;
        }
        String status = readValidStatus();
        if (status == null) {
            System.out.println("Update cancelled.");
            return;
        }

        if (userDao.updateUserRoleAndStatus(targetUserId, role, status)) {
            System.out.println("User role and status updated successfully.");
            logDao.log(currentAdmin.id(), currentAdmin.username(), "UPDATE_USER",
                    "User '" + target.username() + "' (ID " + targetUserId + "): "
                            + target.roles() + "/" + target.status() + " -> " + role + "/" + status);
        } else {
            System.out.println("Update failed. Please check the user ID and database connection.");
        }
    }

    /** Reads an integer safely; 0 is the cancel value. */
    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric value (0 to cancel).");
            }
        }
    }

    /** Returns a canonical role or null when the user cancels with 0. */
    private String readValidRole() {
        while (true) {
            System.out.println("Valid roles: ADMIN, GROOMER, RECEPTIONIST");
            System.out.print("Enter new role (or 0 to cancel): ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) return null;
            switch (input.toUpperCase()) {
                case "ADMIN", "ADMINISTRATOR", "OWNER", "SHOP OWNER" -> { return "ADMIN"; }
                case "GROOMER", "STAFF" -> { return "GROOMER"; }
                case "RECEPTIONIST", "CASHIER" -> { return "RECEPTIONIST"; }
                default -> System.out.println("Invalid role. Please enter ADMIN, GROOMER, or RECEPTIONIST (or 0 to cancel).");
            }
        }
    }

    /** Returns a canonical status or null when the user cancels with 0. */
    private String readValidStatus() {
        while (true) {
            System.out.print("Enter new status (APPROVED/PENDING, or 0 to cancel): ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) return null;
            if (input.equalsIgnoreCase("APPROVED")) return "APPROVED";
            if (input.equalsIgnoreCase("PENDING")) return "PENDING";
            System.out.println("Invalid status. Please enter APPROVED or PENDING, or 0 to cancel.");
        }
    }

    private void approveUser() {
        List<User> pending = userDao.getPendingUsers();
        if (pending.isEmpty()) {
            System.out.println("There are no pending registrations.");
            return;
        }
        System.out.println("\nPending registrations:");
        printUsers(pending);
        int userId = readIntInput("Enter target User ID (0 to cancel): ");
        if (userId == 0) {
            System.out.println("Approval cancelled.");
            return;
        }
        boolean isPending = pending.stream().anyMatch(user -> user.id() == userId);
        if (!isPending) {
            System.out.println("That ID is not in the pending registration list.");
            return;
        }
        if (userDao.approveUser(userId)) {
            System.out.println("User account approved successfully.");
            logDao.log(currentAdmin.id(), currentAdmin.username(), "APPROVE_USER", "Approved user ID " + userId);
        }
        else System.out.println("Approval failed. The account may no longer be pending.");
    }

    /** Renders any user list with aligned ID, username, role, and status columns. */
    private void printUsers(List<User> users) {
        String border = "+" + "-".repeat(5) + "+" + "-".repeat(15) + "+"
                + "-".repeat(16) + "+" + "-".repeat(10) + "+";
        System.out.println(border);
        System.out.printf("|%-5s|%-15s|%-16s|%-10s|%n", "ID", "USERNAME", "ROLE", "STATUS");
        System.out.println(border);
        if (users.isEmpty()) {
            System.out.printf("|%-5s|%-15s|%-16s|%-10s|%n", "-", "No users found", "-", "-");
        } else {
            for (User user : users) {
                System.out.printf("|%-5s|%-15s|%-16s|%-10s|%n", user.id(), shorten(user.username(), 15),
                        shorten(user.roles(), 16), shorten(user.status(), 10));
            }
        }
        System.out.println(border);
    }

    /** Renders activity log entries (newest first). */
    private void printLogs(List<ActivityLog> logs) {
        String border = "+" + "-".repeat(6) + "+" + "-".repeat(21) + "+" + "-".repeat(14) + "+"
                + "-".repeat(15) + "+" + "-".repeat(60) + "+";
        System.out.println("\nACTIVITY LOGS (latest 50, newest first)");
        System.out.println(border);
        System.out.printf("|%-6s|%-21s|%-14s|%-15s|%-60s|%n", "LOG#", "DATE/TIME", "USER", "ACTION", "DETAILS");
        System.out.println(border);
        if (logs.isEmpty()) {
            System.out.printf("|%-6s|%-21s|%-14s|%-15s|%-60s|%n", "-", "-", "-", "-", "No activity yet");
        } else {
            for (ActivityLog l : logs) {
                System.out.printf("|%-6d|%-21s|%-14s|%-15s|%-60s|%n", l.id(), shorten(l.createdAt(), 21),
                        shorten(l.username(), 14), shorten(l.action(), 15), shorten(l.details(), 60));
            }
        }
        System.out.println(border);
    }

    private String shorten(String value, int maxLength) {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
