package net.minecraft.network.packet.s2c.play;

public enum TitlesS2CPacket__Type {
    TITLE(0),
    SUBTITLE(1),
    TIMES(2),
    CLEAR(3),
    RESET(4);

    private int id;

    TitlesS2CPacket__Type(int var3) {
        this.id = var3;
    }

    public int getId() {
        return this.id;
    }

    public static TitlesS2CPacket__Type byId(int var0) {
        for (TitlesS2CPacket__Type var4 : values()) {
            if (var4.getId() == var0) {
                return var4;
            }
        }

        return TITLE;
    }

    public static TitlesS2CPacket__Type byName(String var0) {
        for (TitlesS2CPacket__Type var4 : values()) {
            if (var4.name().equalsIgnoreCase(var0)) {
                return var4;
            }
        }

        return TITLE;
    }

    public static String[] getNames() {
        String[] var0 = new String[values().length];
        int var1 = 0;

        for (TitlesS2CPacket__Type var5 : values()) {
            var0[var1++] = var5.name().toLowerCase();
        }

        return var0;
    }
}

