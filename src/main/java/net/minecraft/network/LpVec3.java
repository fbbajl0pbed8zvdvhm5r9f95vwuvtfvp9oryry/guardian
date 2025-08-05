package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class LpVec3 {
    private static final int DATA_BITS_MASK = 32767;
    private static final int MAPPED_MAX_VALUE = 16383;
    private static final int SCALE_BITS_MASK = 3;
    private static final int CONTINUATION_BIT_MASK = 4;

    public static boolean hasContinuationBit(int i) {
        return (i & 4) == 4;
    }

    public static Vec3 read(ByteBuf byteBuf) {
        int i = byteBuf.readUnsignedByte();
        if (i == 0) {
            return Vec3.ZERO;
        }

        int j = byteBuf.readUnsignedByte();
        long l = byteBuf.readUnsignedInt();
        long m = l << 16 | j << 8 | i;
        double d = m >> 3 & 32767L;
        double e = m >> 18 & 32767L;
        double f = m >> 33 & 32767L;
        int k = i & 3;
        if (hasContinuationBit(i)) {
            k |= VarInt.read(byteBuf) << 2;
        }

        return new Vec3((d / 16383.0 - 1.0) * k, (e / 16383.0 - 1.0) * k, (f / 16383.0 - 1.0) * k);
    }

    public static void write(ByteBuf byteBuf, Vec3 vec3) {
        double d = Math.max(Math.abs(vec3.x), Math.max(Math.abs(vec3.y), Math.abs(vec3.z)));
        if (d < 1.0E-5F) {
            byteBuf.writeByte(0);
        } else {
            int i = Mth.ceil(d);
            boolean bl = (i & 3) != i;
            double e = 0.5 / i;
            long l = (long)((vec3.x * e + 0.5) * 32767.0);
            long m = (long)((vec3.y * e + 0.5) * 32767.0);
            long n = (long)((vec3.z * e + 0.5) * 32767.0);
            int j = bl ? i & 3 | 4 : i;
            long o = j | l << 3 | m << 18 | n << 33;
            byteBuf.writeByte((byte)o);
            byteBuf.writeByte((byte)(o >> 8));
            byteBuf.writeInt((int)(o >> 16));
            if (bl) {
                VarInt.write(byteBuf, i >> 2);
            }
        }
    }
}

