package net.minecraft.network.packet.c2s.play;

public enum PlayerInteractEntityC2SPacket__Action {
    INTERACT(0),
    ATTACK(1);

    private static final PlayerInteractEntityC2SPacket__Action[] ALL = new PlayerInteractEntityC2SPacket__Action[values().length];
    private final int index;

    PlayerInteractEntityC2SPacket__Action(int var3) {
        this.index = var3;
    }

    static {
        for (PlayerInteractEntityC2SPacket__Action var3 : values()) {
            ALL[var3.index] = var3;
        }
    }
}

