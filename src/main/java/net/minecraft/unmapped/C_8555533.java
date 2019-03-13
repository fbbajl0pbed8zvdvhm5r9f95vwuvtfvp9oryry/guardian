package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_8555533 {
    private final C_6780151 f_0204476;
    private final float f_5414956;
    private final int f_1134026;

    public C_8555533(BlockPos blockPos, float f, int i) {
        this(new C_9284621(blockPos), f, i);
    }

    public C_8555533(Vec3d vec3d, float f, int i) {
        this(new C_9284621(new BlockPos(vec3d)), f, i);
    }

    public C_8555533(C_6780151 c_6780151, float f, int i) {
        this.f_0204476 = c_6780151;
        this.f_5414956 = f;
        this.f_1134026 = i;
    }

    public C_6780151 m_7668747() {
        return this.f_0204476;
    }

    public float m_5161526() {
        return this.f_5414956;
    }

    public int m_1537062() {
        return this.f_1134026;
    }
}

