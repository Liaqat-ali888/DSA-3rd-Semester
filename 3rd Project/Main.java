package lifelink;

public class Main {
    private static final AuthService auth = new AuthService();
    private static RequestManager requests;

    public static void main(String[] args) {
        if (!Schema.create()) {
            System.out.println("Cannot start: check config.properties (db.url, db.user, db.password) and that MySQL is running.");
            return;
        }
        requests = new RequestManager();

        while (true) {
            System.out.println("\n================================");
            System.out.println("       LIFELINK BLOOD BANK");
            System.out.println("================================");
            System.out.println("1. Admin Registration");
            System.out.println("2. Admin Login");
            System.out.println("3. Customer Registration");
            System.out.println("4. Customer Login");
            System.out.println("5. Exit");

            int choice = Input.number("Choose: ");
            if (choice == 1) auth.registerAdmin();
            else if (choice == 2) {
                Admin admin = auth.adminLogin();
                if (admin != null) adminMenu(admin);
            } else if (choice == 3) auth.registerCustomer();
            else if (choice == 4) {
                Customer customer = auth.customerLogin();
                if (customer != null) customerMenu(customer);
            } else if (choice == 5) {
                System.out.println("Thank you for using LifeLink.");
                return;
            } else System.out.println("Invalid choice.");
        }
    }

    private static void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- ADMIN DASHBOARD: " + admin.getName() + " ---");
            System.out.println("1. View Blood Inventory");
            System.out.println("2. View All Requests");
            System.out.println("3. Process Next Request");
            System.out.println("4. Search Blood");
            System.out.println("5. View Activity History");
            System.out.println("6. Summary Report");
            System.out.println("7. Logout");
            int choice = Input.number("Choose: ");

            if (choice == 1) requests.showInventory();
            else if (choice == 2) requests.viewAllRequests();
            else if (choice == 3) requests.processNextRequest();
            else if (choice == 4) requests.searchBlood();
            else if (choice == 5) requests.showHistory();
            else if (choice == 6) requests.showSummary();
            else if (choice == 7) return;
            else System.out.println("Invalid choice.");
        }
    }

    private static void customerMenu(Customer customer) {
        while (true) {
            System.out.println("\n--- CUSTOMER DASHBOARD: " + customer.getName() + " ---");
            System.out.println("1. Donate Blood");
            System.out.println("2. Search Available Blood");
            System.out.println("3. Request Blood");
            System.out.println("4. View My Requests");
            System.out.println("5. Accept / Reject Blood Offer");
            System.out.println("6. Logout");
            int choice = Input.number("Choose: ");

            if (choice == 1) requests.createRequest(customer, "DONATION");
            else if (choice == 2) requests.searchBlood();
            else if (choice == 3) requests.createRequest(customer, "BLOOD");
            else if (choice == 4) requests.viewCustomerRequests(customer);
            else if (choice == 5) requests.confirmBlood(customer);
            else if (choice == 6) return;
            else System.out.println("Invalid choice.");
        }
    }
}
