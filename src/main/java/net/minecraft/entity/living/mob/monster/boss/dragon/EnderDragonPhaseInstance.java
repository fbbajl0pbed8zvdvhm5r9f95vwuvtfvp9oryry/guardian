package net.minecraft.entity.living.mob.monster.boss.dragon;

import javax.annotation.Nullable;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public interface EnderDragonPhaseInstance {
    boolean isSitting();

    void clientTick();

    void serverTick();

    void onCrystalDestroyed(EnderCrystalEntity enderCrystalEntity, BlockPos blockPos, DamageSource damageSource, @Nullable PlayerEntity playerEntity);

    void start();

    void end();

    float getFlightSpeed();

    float getTurningSpeed();

    EnderDragonPhase<? extends EnderDragonPhaseInstance> getPhase();

    @Nullable
    Vec3d getTarget();

    float damage(EnderDragonPart enderDragonPart, DamageSource damageSource, float f);
}

