package net.minecraft.network.packet.c2s.play;

import net.minecraft.util.Int2ObjectHashMap;

public enum PlayerHandActionC2SPacket__Action {
    START_DESTROY_BLOCK(0),
    ABORT_DESTROY_BLOCK(1),
    STOP_DESTROY_BLOCK(2),
    DROP_ALL_ITEMS(3),
    DROP_ITEM(4),
    RELEASE_USE_ITEM(5);

    private static final Int2ObjectHashMap BY_ID = new Int2ObjectHashMap();
    private final int id;

    PlayerHandActionC2SPacket__Action(int var3) {
        this.id = var3;
    }

    public static PlayerHandActionC2SPacket__Action byId(int var0) {
        return (PlayerHandActionC2SPacket__Action)BY_ID.get(var0);
    }

    static {
        for (PlayerHandActionC2SPacket__Action var3 : values()) {
            BY_ID.put(var3.id, var3);
        }
    }
}

