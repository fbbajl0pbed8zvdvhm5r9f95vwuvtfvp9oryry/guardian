package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WitherFlowerBlock extends FlowerBlock {
    public WitherFlowerBlock(StatusEffect statusEffect, Block.Properties properties) {
        super(statusEffect, 8, properties);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        return blockState2.isFullBlock(worldView, blockPos2) && block != Blocks.END_GATEWAY;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        VoxelShape voxelShape = this.getShape(blockState, world, blockPos, C_76113457.m_79502571());
        Vec3d vec3d = voxelShape.bounds().center();
        double d = blockPos.getX() + vec3d.x;
        double e = blockPos.getZ() + vec3d.z;

        for (int i = 0; i < 3; i++) {
            if (random.nextBoolean()) {
                world.addParticle(
                    ParticleTypes.SMOKE,
                    d + random.nextFloat() / 5.0F,
                    blockPos.getY() + (0.5 - random.nextFloat()),
                    e + random.nextFloat() / 5.0F,
                    0.0,
                    0.0,
                    0.0
                );
            }
        }
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient && world.getDifficulty() != Difficulty.PEACEFUL) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)entity;
                if (!livingEntity.isInvulnerable(DamageSource.WITHER)) {
                    livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 40));
                }
            }
        }
    }
}

