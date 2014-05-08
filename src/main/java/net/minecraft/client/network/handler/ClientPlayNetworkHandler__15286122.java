package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Action;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__15286122 {
    static {
        try {
            f_10403583[PlayerInfoS2CPacket__Action.ADD_PLAYER.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_10403583[PlayerInfoS2CPacket__Action.UPDATE_GAME_MODE.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_10403583[PlayerInfoS2CPacket__Action.UPDATE_PING.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

