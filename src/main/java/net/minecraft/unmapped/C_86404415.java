package net.minecraft.unmapped;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_86404415 implements C_85554347 {
    private final BlockPos f_88594303;
    private final Vec3d f_53732469;

    public C_86404415(BlockPos blockPos) {
        this.f_88594303 = blockPos;
        this.f_53732469 = new Vec3d(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
    }

    @Override
    public BlockPos m_52161289() {
        return this.f_88594303;
    }

    @Override
    public Vec3d m_10158610() {
        return this.f_53732469;
    }

    @Override
    public boolean m_67566560(LivingEntity livingEntity) {
        return true;
    }

    @Override
    public String toString() {
        return "BlockPosWrapper{pos=" + this.f_88594303 + ", lookAt=" + this.f_53732469 + '}';
    }
}

