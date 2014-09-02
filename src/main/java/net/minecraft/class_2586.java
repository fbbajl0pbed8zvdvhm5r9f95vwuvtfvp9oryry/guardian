package net.minecraft;

public enum class_2586 {
    TITLE,
    SUBTITLE,
    TIMES,
    CLEAR,
    RESET;

    public static class_2586 method_10692(String var0) {
        for (class_2586 var4 : values()) {
            if (var4.name().equalsIgnoreCase(var0)) {
                return var4;
            }
        }

        return TITLE;
    }

    public static String[] method_10691() {
        String[] var0 = new String[values().length];
        int var1 = 0;

        for (class_2586 var5 : values()) {
            var0[var1++] = var5.name().toLowerCase();
        }

        return var0;
    }
}

