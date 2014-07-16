package net.minecraft.server.command.source;

public enum CommandResults__Type {
    SUCCESS_COUNT(0, "SuccessCount"),
    AFFECTED_BLOCKS(1, "AffectedBlocks"),
    AFFECTED_ENTITIES(2, "AffectedEntities"),
    AFFECTED_ITEMS(3, "AffectedItems"),
    QUERY_RESULT(4, "QueryResult");

    final int id;
    final String name;

    CommandResults__Type(int var3, String var4) {
        this.id = var3;
        this.name = var4;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public static String[] getNames() {
        String[] var0 = new String[values().length];
        int var1 = 0;

        for (CommandResults__Type var5 : values()) {
            var0[var1++] = var5.getName();
        }

        return var0;
    }

    public static CommandResults__Type byName(String var0) {
        for (CommandResults__Type var4 : values()) {
            if (var4.getName().equals(var0)) {
                return var4;
            }
        }

        return null;
    }
}

