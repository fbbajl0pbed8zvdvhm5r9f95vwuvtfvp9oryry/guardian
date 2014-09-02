package net.minecraft;

public enum class_2599 {
    SUCCESS_COUNT(0, "SuccessCount"),
    AFFECTED_BLOCKS(1, "AffectedBlocks"),
    AFFECTED_ENTITIES(2, "AffectedEntities"),
    AFFECTED_ITEMS(3, "AffectedItems"),
    QUERY_RESULT(4, "QueryResult");

    final int field_11801;
    final String field_11802;

    class_2599(int var3, String var4) {
        this.field_11801 = var3;
        this.field_11802 = var4;
    }

    public int method_10797() {
        return this.field_11801;
    }

    public String method_10799() {
        return this.field_11802;
    }

    public static String[] method_10800() {
        String[] var0 = new String[values().length];
        int var1 = 0;

        for (class_2599 var5 : values()) {
            var0[var1++] = var5.method_10799();
        }

        return var0;
    }

    public static class_2599 method_10798(String var0) {
        for (class_2599 var4 : values()) {
            if (var4.method_10799().equals(var0)) {
                return var4;
            }
        }

        return null;
    }
}

