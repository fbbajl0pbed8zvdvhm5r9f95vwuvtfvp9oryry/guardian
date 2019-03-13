package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_13556111 {
    private final C_85554347 f_16483614;
    private final float f_40296751;
    private final int f_02023734;

    public C_13556111(BlockPos blockPos, float f, int i) {
        this(new C_86404415(blockPos), f, i);
    }

    public C_13556111(Vec3d vec3d, float f, int i) {
        this(new C_86404415(new BlockPos(vec3d)), f, i);
    }

    public C_13556111(C_85554347 c_85554347, float f, int i) {
        this.f_16483614 = c_85554347;
        this.f_40296751 = f;
        this.f_02023734 = i;
    }

    public C_85554347 m_22040720() {
        return this.f_16483614;
    }

    public float m_39056169() {
        return this.f_40296751;
    }

    public int m_30415766() {
        return this.f_02023734;
    }
}

