package net.minecraft.network.packet.s2c.play;

import java.util.EnumSet;
import java.util.Set;

public enum PlayerMoveS2CPacket__Argument {
    X(0),
    Y(1),
    Z(2),
    YAW(3),
    PITCH(4);

    private int index;

    PlayerMoveS2CPacket__Argument(int var3) {
        this.index = var3;
    }

    private int getFlag() {
        return 1 << this.index;
    }

    private boolean isSet(int var1) {
        return (var1 & this.getFlag()) == this.getFlag();
    }

    public static Set byFlags(int var0) {
        EnumSet var1 = EnumSet.noneOf(PlayerMoveS2CPacket__Argument.class);

        for (PlayerMoveS2CPacket__Argument var5 : values()) {
            if (var5.isSet(var0)) {
                var1.add(var5);
            }
        }

        return var1;
    }

    public static int getFlags(Set var0) {
        int var1 = 0;

        for (PlayerMoveS2CPacket__Argument var3 : var0) {
            var1 |= var3.getFlag();
        }

        return var1;
    }
}

