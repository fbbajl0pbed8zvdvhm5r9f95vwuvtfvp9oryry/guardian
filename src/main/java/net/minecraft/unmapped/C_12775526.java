package net.minecraft.unmapped;

import java.util.List;
import java.util.Optional;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_12775526 implements C_85554347 {
    private final LivingEntity f_34662891;

    public C_12775526(LivingEntity livingEntity) {
        this.f_34662891 = livingEntity;
    }

    @Override
    public BlockPos m_52161289() {
        return new BlockPos(this.f_34662891.x, this.f_34662891.y, this.f_34662891.z);
    }

    @Override
    public Vec3d m_10158610() {
        return new Vec3d(this.f_34662891.x, this.f_34662891.y + this.f_34662891.getEyeHeight(), this.f_34662891.z);
    }

    @Override
    public boolean m_67566560(LivingEntity livingEntity) {
        Optional<List<LivingEntity>> optional = livingEntity.m_14073201().m_55745361(C_72847347.VISIBLE_MOBS);
        return this.f_34662891.isAlive() && optional.isPresent() && optional.get().contains(this.f_34662891);
    }

    @Override
    public String toString() {
        return "EntityPosWrapper for " + this.f_34662891;
    }
}

