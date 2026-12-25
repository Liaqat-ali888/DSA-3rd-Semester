package lifelink;

public class AuthService {
    private final UserDAO dao = new UserDAO();

    public void registerAdmin() {
        System.out.println("\n--- ADMIN REGISTRATION ---");
        String expected = Config.adminKey();
        if (expected == null || expected.length() == 0) {
            System.out.println("Admin registration is disabled: admin.key is not set in config.properties.");
            return;
        }
        String key = Input.secret("Admin registration key: ");
        if (!key.equals(expected)) {
            System.out.println("Wrong admin registration key.");
            return;
        }
        String name = Input.name("Name: ");
        String username = Input.username("Username: ");
        if (dao.usernameExists(username, true)) {
            System.out.println("Username already exists or database could not be checked.");
            return;
        }
        String password = Input.newPassword();
        if (dao.registerAdmin(name, username, password))
            System.out.println("Admin registered successfully.");
        else
            System.out.println("Admin registration failed.");
    }

    public void registerCustomer() {
        System.out.println("\n--- CUSTOMER REGISTRATION ---");
        String name = Input.name("Name: ");
        String city = Input.city("City: ");
        int age = Input.age("Age (18-100): ");
        String username = Input.username("Username: ");
        if (dao.usernameExists(username, false)) {
            System.out.println("Username already exists or database could not be checked.");
            return;
        }
        String password = Input.newPassword();
        if (dao.registerCustomer(name, city, age, username, password))
            System.out.println("Customer registered successfully.");
        else
            System.out.println("Customer registration failed.");
    }

    public Admin adminLogin() {
        System.out.println("\n--- ADMIN LOGIN ---");
        String username = Input.text("Username: ");
        String password = Input.secret("Password: ");
        Admin admin = dao.loginAdmin(username, password);
        if (admin == null) System.out.println("Invalid username or password.");
        else System.out.println("Welcome " + admin.getName());
        return admin;
    }

    public Customer customerLogin() {
        System.out.println("\n--- CUSTOMER LOGIN ---");
        String username = Input.text("Username: ");
        String password = Input.secret("Password: ");
        Customer customer = dao.loginCustomer(username, password);
        if (customer == null) System.out.println("Invalid username or password.");
        else System.out.println("Welcome " + customer.getName());
        return customer;
    }
}
