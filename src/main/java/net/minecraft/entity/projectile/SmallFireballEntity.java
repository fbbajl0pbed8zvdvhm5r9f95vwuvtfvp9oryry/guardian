package net.minecraft.entity.projectile;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.unmapped.C_44029030;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class SmallFireballEntity extends C_44029030 {
    public SmallFireballEntity(EntityType<? extends SmallFireballEntity> entityType, World world) {
        super(entityType, world);
    }

    public SmallFireballEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(EntityType.SMALL_FIREBALL, livingEntity, d, e, f, world);
    }

    public SmallFireballEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(EntityType.SMALL_FIREBALL, d, e, f, g, h, i, world);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!this.world.isClient) {
            if (hitResult.getType() == HitResult.Type.ENTITY) {
                Entity entity = ((EntityHitResult)hitResult).getEntity();
                if (!entity.isImmuneToFire()) {
                    int i = entity.m_21897470();
                    entity.setOnFireFor(5);
                    boolean bl = entity.takeDamage(DamageSource.fireball(this, this.shooter), 5.0F);
                    if (bl) {
                        this.damageEntity(this.shooter, entity);
                    } else {
                        entity.m_46492249(i);
                    }
                }
            } else if (this.shooter == null || !(this.shooter instanceof MobEntity) || this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
                BlockHitResult blockHitResult = (BlockHitResult)hitResult;
                BlockPos blockPos = blockHitResult.getPos().offset(blockHitResult.getFace());
                if (this.world.isAir(blockPos)) {
                    this.world.setBlockState(blockPos, Blocks.FIRE.defaultState());
                }
            }

            this.remove();
        }
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return false;
    }
}

