package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class MagmaBlock extends Block {
    public MagmaBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        if (!entity.isImmuneToFire() && entity instanceof LivingEntity && !EnchantmentHelper.getFrostWalkerLevel((LivingEntity)entity)) {
            entity.takeDamage(DamageSource.HOT_FLOOR, 1.0F);
        }

        super.onSteppedOn(world, blockPos, entity);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return 15728880;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        BubbleColumnBlock.growColumn(world, blockPos.up(), true);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.UP && blockState2.getBlock() == Blocks.WATER) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(worldAccess));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        BlockPos blockPos2 = blockPos.up();
        if (world.getFluidState(blockPos).is(FluidTags.WATER)) {
            world.playSound(
                null,
                blockPos,
                SoundEvents.BLOCK_FIRE_EXTINGUISH,
                SoundCategory.BLOCKS,
                0.5F,
                2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F
            );
            if (world instanceof ServerWorld) {
                ((ServerWorld)world)
                    .addParticle(ParticleTypes.LARGE_SMOKE, blockPos2.getX() + 0.5, blockPos2.getY() + 0.25, blockPos2.getZ() + 0.5, 8, 0.5, 0.25, 0.5, 0.0);
            }
        }
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 20;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return entityType.m_03533563();
    }

    @Override
    public boolean needsPostProcessing(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }
}

