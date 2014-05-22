package net.minecraft.network.packet.s2c.play;

public enum TitlesS2CPacket__Type {
    TITLE,
    SUBTITLE,
    TIMES,
    CLEAR,
    RESET;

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

