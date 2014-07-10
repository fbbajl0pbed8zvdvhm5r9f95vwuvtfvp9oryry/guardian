package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Action;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket__Type;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__15286122 {
    static {
        try {
            f_10403583[PlayerInfoS2CPacket__Action.ADD_PLAYER.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_10403583[PlayerInfoS2CPacket__Action.UPDATE_GAME_MODE.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_10403583[PlayerInfoS2CPacket__Action.UPDATE_PING.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_10403583[PlayerInfoS2CPacket__Action.UPDATE_DISPLAY_NAME.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        f_08639448 = new int[TitlesS2CPacket__Type.values().length];

        try {
            f_08639448[TitlesS2CPacket__Type.TITLE.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_08639448[TitlesS2CPacket__Type.SUBTITLE.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_08639448[TitlesS2CPacket__Type.RESET.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

