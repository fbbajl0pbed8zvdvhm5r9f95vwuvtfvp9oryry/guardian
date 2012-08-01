package net.minecraft;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class SharedConstants {
    public static final String VALID_CHAT_CHARACTERS = getValidChatCharString();
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

    private static String getValidChatCharString() {
        String var0 = "";

        try {
            BufferedReader var1 = new BufferedReader(new InputStreamReader(SharedConstants.class.getResourceAsStream("/font.txt"), "UTF-8"));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                if (!var2.startsWith("#")) {
                    var0 = var0 + var2;
                }
            }

            var1.close();
        } catch (Exception var3) {
        }

        return var0;
    }

    public static final boolean isValidChatChar(char var0) {
        return var0 != 167 && (VALID_CHAT_CHARACTERS.indexOf(var0) >= 0 || var0 > ' ');
    }

    @Environment(EnvType.CLIENT)
    public static String stripInvalidChars(String var0) {
        StringBuilder var1 = new StringBuilder();

        for (char var5 : var0.toCharArray()) {
            if (isValidChatChar(var5)) {
                var1.append(var5);
            }
        }

        return var1.toString();
    }
}

