package lifelink;

/** Input rules used by registration and request screens. */
public class Validator {
    public static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    public static boolean name(String s) {
        if (s == null || s.length() < 2 || s.length() > 60) return false;
        boolean letter = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) letter = true;
            else if (c != ' ' && c != '.' && c != '-' && c != '\'') return false;
        }
        return letter;
    }

    public static boolean city(String s) {
        if (s == null || s.length() < 2 || s.length() > 40) return false;
        boolean letter = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) letter = true;
            else if (c != ' ' && c != '-') return false;
        }
        return letter;
    }

    public static boolean username(String s) {
        if (s == null || s.length() < 3 || s.length() > 30) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') return false;
        }
        return true;
    }

    public static boolean password(String s) {
        if (s == null || s.length() < 8 || s.length() > 64) return false;
        boolean letter = false, digit = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return letter && digit;
    }

    public static boolean age(int age) { return age >= 18 && age <= 100; }
    public static boolean units(int units) { return units >= 1 && units <= 20; }

    public static boolean bloodGroup(String group) {
        for (int i = 0; i < BLOOD_GROUPS.length; i++)
            if (TextUtil.same(BLOOD_GROUPS[i], group)) return true;
        return false;
    }
}
