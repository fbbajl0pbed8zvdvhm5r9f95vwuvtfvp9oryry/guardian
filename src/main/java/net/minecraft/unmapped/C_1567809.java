package net.minecraft.unmapped;

import java.util.List;
import java.util.Optional;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class C_1567809 implements C_6780151 {
    private final LivingEntity f_5554766;

    public C_1567809(LivingEntity livingEntity) {
        this.f_5554766 = livingEntity;
    }

    @Override
    public BlockPos m_3781350() {
        return new BlockPos(this.f_5554766.x, this.f_5554766.y, this.f_5554766.z);
    }

    @Override
    public Vec3d m_6506125() {
        return new Vec3d(this.f_5554766.x, this.f_5554766.y + this.f_5554766.getEyeHeight(), this.f_5554766.z);
    }

    @Override
    public boolean m_6323424(LivingEntity livingEntity) {
        Optional<List<LivingEntity>> optional = livingEntity.m_2916169().m_5688486(C_9625670.f_7030087);
        return this.f_5554766.isAlive() && optional.isPresent() && optional.get().contains(this.f_5554766);
    }

    @Override
    public String toString() {
        return "EntityPosWrapper for " + this.f_5554766;
    }
}

