package net.minecraft.network.encoding;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class VelocityEncoding {
    private static final int MAX_15_BIT_INT = 32767;
    private static final int MAX_14_BIT_INT = 16383;
    private static final int SLOW_BIT_MASK = 3;
    private static final int FAST_MARKER_BIT_MASK = 4;

    public static boolean hasFastMarkerBit(int maxDirectionalVelocity) {
        return (maxDirectionalVelocity & 4) == 4;
    }

    public static Vec3d readVelocity(ByteBuf buf) {
        int i = buf.readUnsignedByte();
        if (i == 0) {
            return Vec3d.ZERO;
        }

        int j = buf.readUnsignedByte();
        long l = buf.readUnsignedInt();
        long m = l << 16 | j << 8 | i;
        double d = m >> 3 & 32767L;
        double e = m >> 18 & 32767L;
        double f = m >> 33 & 32767L;
        int k = i & 3;
        if (hasFastMarkerBit(i)) {
            k |= VarInts.read(buf) << 2;
        }

        return new Vec3d((d / 16383.0 - 1.0) * k, (e / 16383.0 - 1.0) * k, (f / 16383.0 - 1.0) * k);
    }

    public static void writeVelocity(ByteBuf buf, Vec3d velocity) {
        double d = Math.max(Math.abs(velocity.x), Math.max(Math.abs(velocity.y), Math.abs(velocity.z)));
        if (d < 1.0E-5F) {
            buf.writeByte(0);
        } else {
            int i = MathHelper.ceil(d);
            boolean bl = (i & 3) != i;
            double e = 0.5 / i;
            long l = (long)((velocity.x * e + 0.5) * 32767.0);
            long m = (long)((velocity.y * e + 0.5) * 32767.0);
            long n = (long)((velocity.z * e + 0.5) * 32767.0);
            int j = bl ? i & 3 | 4 : i;
            long o = j | l << 3 | m << 18 | n << 33;
            buf.writeByte((byte)o);
            buf.writeByte((byte)(o >> 8));
            buf.writeInt((int)(o >> 16));
            if (bl) {
                VarInts.write(buf, i >> 2);
            }
        }
    }
}

