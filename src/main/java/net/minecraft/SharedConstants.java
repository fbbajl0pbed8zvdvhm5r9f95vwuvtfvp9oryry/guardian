package net.minecraft;

public class SharedConstants {
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

    public static boolean isValidChatChar(char c) {
        return c != 167 && c >= ' ' && c != 127;
    }

    public static String stripInvalidChars(String string) {
        StringBuilder stringBuilder = new StringBuilder();

        for (char c : string.toCharArray()) {
            if (isValidChatChar(c)) {
                stringBuilder.append(c);
            }
        }

        return stringBuilder.toString();
    }
}

