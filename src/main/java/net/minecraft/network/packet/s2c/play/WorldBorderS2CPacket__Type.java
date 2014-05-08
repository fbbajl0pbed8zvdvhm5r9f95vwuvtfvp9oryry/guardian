package net.minecraft.network.packet.s2c.play;

public enum WorldBorderS2CPacket__Type {
    SET_SIZE(0),
    LERP_SIZE(1),
    SET_CENTER(2),
    INITIALIZE(3),
    SET_WARNING_TIME(4),
    SET_WARNING_BLOCKS(5);

    private static final WorldBorderS2CPacket__Type[] BY_ID = new WorldBorderS2CPacket__Type[values().length];
    private final int id;

    WorldBorderS2CPacket__Type(int var3) {
        this.id = var3;
    }

    static {
        for (WorldBorderS2CPacket__Type var3 : values()) {
            BY_ID[var3.id] = var3;
        }
    }
}

