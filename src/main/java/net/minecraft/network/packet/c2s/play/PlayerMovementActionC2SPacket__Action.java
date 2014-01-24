package net.minecraft.network.packet.c2s.play;

import net.minecraft.util.Int2ObjectHashMap;

public enum PlayerMovementActionC2SPacket__Action {
    START_SNEAKING(0),
    STOP_SNEAKING(1),
    STOP_SLEEPING(2),
    START_SPRINTING(3),
    STOP_SPRINTING(4),
    RIDING_JUMP(5),
    OPEN_HORSE_INVENTORY(6);

    private static final Int2ObjectHashMap BY_ID = new Int2ObjectHashMap();
    private final int id;

    PlayerMovementActionC2SPacket__Action(int var3) {
        this.id = var3;
    }

    public static PlayerMovementActionC2SPacket__Action byId(int var0) {
        return (PlayerMovementActionC2SPacket__Action)BY_ID.get(var0);
    }

    static {
        for (PlayerMovementActionC2SPacket__Action var3 : values()) {
            BY_ID.put(var3.id, var3);
        }
    }
}

