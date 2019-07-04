package net.minecraft.unmapped;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_9284621 implements C_6780151 {
    private final BlockPos f_6982046;
    private final Vec3d f_1681945;

    public C_9284621(BlockPos blockPos) {
        this.f_6982046 = blockPos;
        this.f_1681945 = new Vec3d(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
    }

    @Override
    public BlockPos m_3781350() {
        return this.f_6982046;
    }

    @Override
    public Vec3d m_6506125() {
        return this.f_1681945;
    }

    @Override
    public boolean m_6323424(LivingEntity livingEntity) {
        return true;
    }

    @Override
    public String toString() {
        return "BlockPosWrapper{pos=" + this.f_6982046 + ", lookAt=" + this.f_1681945 + '}';
    }
}

