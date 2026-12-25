package lifelink;

import java.io.Console;
import java.util.Scanner;

/** Console input helpers. Every "ask" method repeats until the value is valid. */
public class Input {
    private static final Scanner SC = new Scanner(System.in);

    private static String rawLine(String message) {
        System.out.print(message);
        if (!SC.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Exiting.");
            System.exit(0);
        }
        return SC.nextLine();
    }

    public static String text(String message) { return TextUtil.trim(rawLine(message)); }

    /** Reads a secret without echo when a real console exists. */
    public static String secret(String message) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword(message);
            if (chars == null) System.exit(0);
            return new String(chars);
        }
        return rawLine(message);
    }

    public static int number(String message) {
        while (true) {
            try {
                return TextUtil.toInt(text(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public static boolean yesNo(String message) {
        while (true) {
            String answer = text(message);
            if (TextUtil.same(answer, "Y")) return true;
            if (TextUtil.same(answer, "N")) return false;
            System.out.println("Please type Y or N.");
        }
    }

    public static String name(String message) {
        while (true) {
            String v = text(message);
            if (Validator.name(v)) return v;
            System.out.println("Invalid name. Use 2-60 letters (spaces, . - ' are allowed).");
        }
    }

    public static String city(String message) {
        while (true) {
            String v = text(message);
            if (Validator.city(v)) return TextUtil.title(v);
            System.out.println("Invalid city. Use 2-40 letters (spaces and - are allowed).");
        }
    }

    public static String username(String message) {
        while (true) {
            String v = text(message);
            if (Validator.username(v)) return v;
            System.out.println("Invalid username. Use 3-30 letters, digits or underscore.");
        }
    }

    public static String newPassword() {
        while (true) {
            String p = secret("Password (min 8 characters, letters and digits): ");
            if (!Validator.password(p)) {
                System.out.println("Weak password. Use 8-64 characters with at least one letter and one digit.");
                continue;
            }
            if (!p.equals(secret("Confirm password: "))) {
                System.out.println("Passwords do not match.");
                continue;
            }
            return p;
        }
    }

    public static int age(String message) {
        while (true) {
            int v = number(message);
            if (Validator.age(v)) return v;
            System.out.println("Age must be between 18 and 100.");
        }
    }

    public static int units(String message) {
        while (true) {
            int v = number(message);
            if (Validator.units(v)) return v;
            System.out.println("Units must be between 1 and 20.");
        }
    }

    public static String bloodGroup(String message) {
        while (true) {
            String v = TextUtil.upper(text(message));
            if (Validator.bloodGroup(v)) return v;
            System.out.println("Invalid blood group. Use A+, A-, B+, B-, AB+, AB-, O+ or O-.");
        }
    }
}
