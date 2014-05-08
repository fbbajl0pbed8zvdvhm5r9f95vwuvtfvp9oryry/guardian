package net.minecraft.network.packet.s2c.play;

public enum PlayerInfoS2CPacket__Action {
    ADD_PLAYER(0),
    UPDATE_GAME_MODE(1),
    UPDATE_PING(2),
    REMOVE_PLAYER(3);

    private static final PlayerInfoS2CPacket__Action[] BY_ID = new PlayerInfoS2CPacket__Action[values().length];
    private final int id;

    PlayerInfoS2CPacket__Action(int var3) {
        this.id = var3;
    }

    static {
        for (PlayerInfoS2CPacket__Action var3 : values()) {
            BY_ID[var3.id] = var3;
        }
    }
}

