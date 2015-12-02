package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EnderPearlEntity extends ThrownEntity {
    private LivingEntity owner;

    public EnderPearlEntity(World world) {
        super(world);
    }

    public EnderPearlEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
        this.owner = livingEntity;
    }

    @Environment(EnvType.CLIENT)
    public EnderPearlEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        LivingEntity livingEntity = this.getThrower();
        if (hitResult.entity != null) {
            if (hitResult.entity == this.owner) {
                return;
            }

            hitResult.entity.takeDamage(DamageSource.thrown(this, livingEntity), 0.0F);
        }

        if (hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getBlock() == Blocks.WEB) {
                if (!this.world.isClient) {
                    ItemStack itemStack = new ItemStack(Items.ENDER_PEARL);
                    this.world.addEntity(new ItemEntity(this.world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, itemStack));
                    this.remove();
                }

                return;
            }

            if (!blockState.isOpaque()) {
                return;
            }

            BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
            if (blockEntity instanceof EndGatewayBlockEntity) {
                EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)blockEntity;
                if (livingEntity != null) {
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
                    ParticleType.PORTAL, this.x, this.y + this.random.nextDouble() * 2.0, this.z, this.random.nextGaussian(), 0.0, this.random.nextGaussian()
                );
        }

        if (!this.world.isClient) {
            if (livingEntity instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
                if (serverPlayerEntity.networkHandler.getConnection().isConnected()
                    && serverPlayerEntity.world == this.world
                    && !serverPlayerEntity.isSleeping()) {
                    if (this.random.nextFloat() < 0.05F && this.world.getGameRules().getBoolean("doMobSpawning")) {
                        EndermiteEntity endermiteEntity = new EndermiteEntity(this.world);
                        endermiteEntity.setPlayerSpawned(true);
                        endermiteEntity.setPositionAndAngles(livingEntity.x, livingEntity.y, livingEntity.z, livingEntity.yaw, livingEntity.pitch);
                        this.world.addEntity(endermiteEntity);
                    }

                    if (livingEntity.isRiding()) {
                        this.stopRiding();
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
}

