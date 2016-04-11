package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public abstract class AbstractEnderDragonPhaseInstance implements EnderDragonPhaseInstance {
    protected final EnderDragonEntity dragon;

    public AbstractEnderDragonPhaseInstance(EnderDragonEntity enderDragonEntity) {
        this.dragon = enderDragonEntity;
    }

    @Override
    public boolean isSitting() {
        return false;
    }

    @Override
    public void clientTick() {
    }

    @Override
    public void serverTick() {
    }

    @Override
    public void onCrystalDestroyed(EnderCrystalEntity enderCrystalEntity, BlockPos blockPos, DamageSource damageSource, @Nullable PlayerEntity playerEntity) {
    }

    @Override
    public void start() {
    }

    @Override
    public void end() {
    }

    @Override
    public float getFlightSpeed() {
        return 0.6F;
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return null;
    }

    @Override
    public float damage(EnderDragonPart enderDragonPart, DamageSource damageSource, float f) {
        return f;
    }

    @Override
    public float getTurningSpeed() {
        float f = MathHelper.sqrt(this.dragon.velocityX * this.dragon.velocityX + this.dragon.velocityZ * this.dragon.velocityZ) + 1.0F;
        float g = Math.min(f, 40.0F);
        return 0.7F / g / f;
    }
}

