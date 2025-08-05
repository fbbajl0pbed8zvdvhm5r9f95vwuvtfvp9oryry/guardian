package net.minecraft.network.packet.s2c.play;

import io.netty.buffer.ByteBuf;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public enum PositionFlag {
    X(0),
    Y(1),
    Z(2),
    Y_ROT(3),
    X_ROT(4),
    DELTA_X(5),
    DELTA_Y(6),
    DELTA_Z(7),
    ROTATE_DELTA(8);

    public static final Set<PositionFlag> VALUES = Set.of(values());
    public static final Set<PositionFlag> ROT = Set.of(X_ROT, Y_ROT);
    public static final Set<PositionFlag> DELTA = Set.of(DELTA_X, DELTA_Y, DELTA_Z, ROTATE_DELTA);
    public static final PacketCodec<ByteBuf, Set<PositionFlag>> PACKET_CODEC = PacketCodecs.INTEGER.xmap(PositionFlag::getFlags, PositionFlag::getBitfield);
    private final int shift;

    @SafeVarargs
    public static Set<PositionFlag> combine(Set<PositionFlag>... sets) {
        HashSet<PositionFlag> hashSet = new HashSet<>();

        for (Set<PositionFlag> set : sets) {
            hashSet.addAll(set);
        }

        return hashSet;
    }

    public static Set<PositionFlag> method_73097(boolean bl, boolean bl2) {
        Set<PositionFlag> set = EnumSet.noneOf(PositionFlag.class);
        if (bl) {
            set.add(Y_ROT);
        }

        if (bl2) {
            set.add(X_ROT);
        }

        return set;
    }

    public static Set<PositionFlag> method_73098(boolean bl, boolean bl2, boolean bl3) {
        Set<PositionFlag> set = EnumSet.noneOf(PositionFlag.class);
        if (bl) {
            set.add(X);
        }

        if (bl2) {
            set.add(Y);
        }

        if (bl3) {
            set.add(Z);
        }

        return set;
    }

    public static Set<PositionFlag> method_73099(boolean bl, boolean bl2, boolean bl3) {
        Set<PositionFlag> set = EnumSet.noneOf(PositionFlag.class);
        if (bl) {
            set.add(DELTA_X);
        }

        if (bl2) {
            set.add(DELTA_Y);
        }

        if (bl3) {
            set.add(DELTA_Z);
        }

        return set;
    }

    PositionFlag(final int shift) {
        this.shift = shift;
    }

    private int getMask() {
        return 1 << this.shift;
    }

    private boolean isSet(int mask) {
        return (mask & this.getMask()) == this.getMask();
    }

    public static Set<PositionFlag> getFlags(int mask) {
        Set<PositionFlag> set = EnumSet.noneOf(PositionFlag.class);

        for (PositionFlag positionFlag : values()) {
            if (positionFlag.isSet(mask)) {
                set.add(positionFlag);
            }
        }

        return set;
    }

    public static int getBitfield(Set<PositionFlag> flags) {
        int i = 0;

        for (PositionFlag positionFlag : flags) {
            i |= positionFlag.getMask();
        }

        return i;
    }
}

