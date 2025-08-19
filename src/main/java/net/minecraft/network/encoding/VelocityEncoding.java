package net.minecraft.network.encoding;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class VelocityEncoding {
    private static final int field_62269 = 15;
    private static final int MAX_15_BIT_INT = 32767;
    private static final double field_62270 = 32766.0;
    private static final int field_62271 = 2;
    private static final int SLOW_BIT_MASK = 3;
    private static final int field_62272 = 4;
    private static final int field_62273 = 3;
    private static final int field_62274 = 18;
    private static final int field_62275 = 33;
    public static final double field_62267 = 1.7179869183E10;
    public static final double field_62268 = 3.051944088384301E-5;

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
        long n = i & 3;
        if (hasFastMarkerBit(i)) {
            n |= (VarInts.read(buf) & 4294967295L) << 2;
        }

        return new Vec3d(method_73552(m >> 3) * n, method_73552(m >> 18) * n, method_73552(m >> 33) * n);
    }

    public static void writeVelocity(ByteBuf buf, Vec3d velocity) {
        double d = method_73551(velocity.x);
        double e = method_73551(velocity.y);
        double f = method_73551(velocity.z);
        double g = MathHelper.absMax(d, MathHelper.absMax(e, f));
        if (g < 3.051944088384301E-5) {
            buf.writeByte(0);
        } else {
            long l = MathHelper.method_73296(g);
            boolean bl = (l & 3L) != l;
            long m = bl ? l & 3L | 4L : l;
            long n = method_73553(d / l) << 3;
            long o = method_73553(e / l) << 18;
            long p = method_73553(f / l) << 33;
            long q = m | n | o | p;
            buf.writeByte((byte)q);
            buf.writeByte((byte)(q >> 8));
            buf.writeInt((int)(q >> 16));
            if (bl) {
                VarInts.write(buf, (int)(l >> 2));
            }
        }
    }

    private static double method_73551(double d) {
        return Double.isNaN(d) ? 0.0 : Math.clamp(d, -1.7179869183E10, 1.7179869183E10);
    }

    private static long method_73553(double d) {
        return Math.round((d * 0.5 + 0.5) * 32766.0);
    }

    private static double method_73552(long l) {
        return Math.min(l & 32767L, 32766.0) * 2.0 / 32766.0 - 1.0;
    }
}

