package net.minecraft.entity.projectile;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_17999321;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

public class EnderPearlEntity extends C_17999321 {
    private LivingEntity owner;

    public EnderPearlEntity(EntityType<? extends EnderPearlEntity> entityType, World world) {
        super(entityType, world);
    }

    public EnderPearlEntity(World world, LivingEntity livingEntity) {
        super(EntityType.ENDER_PEARL, livingEntity, world);
        this.owner = livingEntity;
    }

    @Environment(EnvType.CLIENT)
    public EnderPearlEntity(World world, double d, double e, double f) {
        super(EntityType.ENDER_PEARL, d, e, f, world);
    }

    @Override
    protected Item m_05314140() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        LivingEntity livingEntity = this.getThrower();
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            Entity entity = ((EntityHitResult)hitResult).getEntity();
            if (entity == this.owner) {
                return;
            }

            entity.takeDamage(DamageSource.thrown(this, livingEntity), 0.0F);
        }

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getPos();
            BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
            if (blockEntity instanceof EndGatewayBlockEntity) {
                EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)blockEntity;
                if (livingEntity != null) {
                    if (livingEntity instanceof ServerPlayerEntity) {
                        CriterionTriggers.ENTER_BLOCK.run((ServerPlayerEntity)livingEntity, this.world.getBlockState(blockPos));
                    }

                    endGatewayBlockEntity.teleport(livingEntity);
                    this.remove();
                    return;
                }

                endGatewayBlockEntity.teleport(this);
                return;
            }
        }

        for (int i = 0; i < 32; i++) {
            this.world
                .addParticle(
                    ParticleTypes.PORTAL, this.x, this.y + this.random.nextDouble() * 2.0, this.z, this.random.nextGaussian(), 0.0, this.random.nextGaussian()
                );
        }

        if (!this.world.isClient) {
            if (livingEntity instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
                if (serverPlayerEntity.networkHandler.getConnection().isConnected()
                    && serverPlayerEntity.world == this.world
                    && !serverPlayerEntity.isSleeping()) {
                    if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) {
                        EndermiteEntity endermiteEntity = EntityType.ENDERMITE.create(this.world);
                        endermiteEntity.setPlayerSpawned(true);
                        endermiteEntity.setPositionAndAngles(livingEntity.x, livingEntity.y, livingEntity.z, livingEntity.yaw, livingEntity.pitch);
                        this.world.addEntity(endermiteEntity);
                    }

                    if (livingEntity.isRiding()) {
                        livingEntity.stopRiding();
                    }

                    livingEntity.teleport(this.x, this.y, this.z);
                    livingEntity.fallDistance = 0.0F;
                    livingEntity.takeDamage(DamageSource.FALL, 5.0F);
                }
            } else if (livingEntity != null) {
                livingEntity.teleport(this.x, this.y, this.z);
                livingEntity.fallDistance = 0.0F;
            }

            this.remove();
        }
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.getThrower();
        if (livingEntity != null && livingEntity instanceof PlayerEntity && !livingEntity.isAlive()) {
            this.remove();
        } else {
            super.tick();
        }
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionType dimensionType) {
        if (this.thrower.dimension != dimensionType) {
            this.thrower = null;
        }

        return super.changeDimension(dimensionType);
    }
}

