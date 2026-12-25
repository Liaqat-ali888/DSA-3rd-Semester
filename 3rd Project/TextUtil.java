package lifelink;

public class TextUtil {
    public static String trim(String value) {
        int start = 0;
        int end = value.length() - 1;
        while (start <= end && value.charAt(start) <= ' ') start++;
        while (end >= start && value.charAt(end) <= ' ') end--;
        return value.substring(start, end + 1);
    }

    public static boolean same(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        for (int i = 0; i < a.length(); i++) {
            char x = a.charAt(i);
            char y = b.charAt(i);
            if (x >= 'a' && x <= 'z') x = (char)(x - 32);
            if (y >= 'a' && y <= 'z') y = (char)(y - 32);
            if (x != y) return false;
        }
        return true;
    }

    public static String upper(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= 'a' && c <= 'z') c = (char)(c - 32);
            result.append(c);
        }
        return result.toString();
    }

    /** "kARACHI  city" -> "Karachi City" (single spaces, capital first letters). */
    public static String title(String value) {
        StringBuilder result = new StringBuilder();
        boolean startOfWord = true;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == ' ' || c == '-') {
                if (c == '-' || (result.length() > 0 && result.charAt(result.length() - 1) != ' '))
                    result.append(c);
                startOfWord = true;
            } else {
                if (startOfWord && c >= 'a' && c <= 'z') c = (char)(c - 32);
                else if (!startOfWord && c >= 'A' && c <= 'Z') c = (char)(c + 32);
                result.append(c);
                startOfWord = false;
            }
        }
        return trim(result.toString());
    }

    public static int toInt(String value) {
        value = trim(value);
        if (value.length() == 0) throw new NumberFormatException();
        int sign = 1, i = 0;
        long number = 0;
        if (value.charAt(0) == '-') { sign = -1; i = 1; }
        if (i == value.length()) throw new NumberFormatException();
        for (; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') throw new NumberFormatException();
            number = number * 10 + (c - '0');
            if (number > Integer.MAX_VALUE) throw new NumberFormatException();
        }
        return (int) (number * sign);
    }
}
