package net.minecraft.network.packet.c2s.play;

public enum ClientStatusC2SPacket__Status {
    PERFORM_RESPAWN(0),
    REQUEST_STATS(1),
    OPEN_INVENTORY_ACHIEVEMENT(2);

    private final int index;
    private static final ClientStatusC2SPacket__Status[] ALL = new ClientStatusC2SPacket__Status[values().length];

    ClientStatusC2SPacket__Status(int var3) {
        this.index = var3;
    }

    static {
        for (ClientStatusC2SPacket__Status var3 : values()) {
            ALL[var3.index] = var3;
        }
    }
}

