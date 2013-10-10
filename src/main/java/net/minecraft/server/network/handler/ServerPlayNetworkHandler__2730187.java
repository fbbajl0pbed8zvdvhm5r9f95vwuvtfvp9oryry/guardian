package net.minecraft.server.network.handler;

import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;

// $VF: synthetic class
class ServerPlayNetworkHandler__2730187 {
    static {
        try {
            f_8795992[ClientStatusC2SPacket__Status.PERFORM_RESPAWN.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_8795992[ClientStatusC2SPacket__Status.REQUEST_STATS.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_8795992[ClientStatusC2SPacket__Status.OPEN_INVENTORY_ACHIEVEMENT.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

