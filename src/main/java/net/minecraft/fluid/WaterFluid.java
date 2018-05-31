package net.minecraft.fluid;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.BubbleColumnBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class WaterFluid extends FlowingFluid {
    @Override
    public FluidState asFlowing(int i, boolean bl) {
        return Fluids.FLOWING_WATER.defaultState().set(LEVEL, i).set(FALLING, bl);
    }

    @Override
    public FluidState asSource(boolean bl) {
        return Fluids.WATER.defaultState().set(FALLING, bl);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public Item asItem() {
        return Items.WATER_BUCKET;
    }

    @Override
    protected boolean canConvertToSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
        if (!fluidState.isSource() && !fluidState.get(FALLING)) {
            if (random.nextInt(64) == 0) {
                world.playSound(
                    blockPos.getX() + 0.5,
                    blockPos.getY() + 0.5,
                    blockPos.getZ() + 0.5,
                    SoundEvents.BLOCK_WATER_AMBIENT,
                    SoundCategory.BLOCKS,
                    random.nextFloat() * 0.25F + 0.75F,
                    random.nextFloat() + 0.5F,
                    false
                );
            }
        } else if (random.nextInt(10) == 0) {
            world.addParticle(
                ParticleTypes.SUSPENDED,
                blockPos.getX() + random.nextFloat(),
                blockPos.getY() + random.nextFloat(),
                blockPos.getZ() + random.nextFloat(),
                0.0,
                0.0,
                0.0
            );
        }

        BlockState blockState = world.getBlockState(blockPos.down());
        if (blockState.getBlock() == Blocks.BUBBLE_COLUMN) {
            boolean bl = blockState.get(BubbleColumnBlock.DRAG);
            if (bl) {
                world.addGlobalParticle(ParticleTypes.CURRENT_DOWN, blockPos.getX() + 0.5, blockPos.getY() + 0.8, blockPos.getZ(), 0.0, 0.0, 0.0);
            } else {
                double d = blockPos.getX() + random.nextFloat();
                double e = blockPos.getY() + 1.05;
                double f = blockPos.getZ() + random.nextFloat();
                world.addGlobalParticle(ParticleTypes.BUBBLE_POP, d, e, f, 0.0, 0.0, 0.0);
                world.playSound(
                    d,
                    e,
                    f,
                    SoundEvents.BLOCK_BUBBLE_COLUMN_BUBBLE_POP,
                    SoundCategory.BLOCKS,
                    0.2F + random.nextFloat() * 0.2F,
                    0.9F + random.nextFloat() * 0.15F,
                    false
                );
            }
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    @Override
    public ParticleOptions getDripParticle() {
        return ParticleTypes.DRIPPING_WATER;
    }

    @Override
    protected void beforeBreakBlock(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        blockState.dropItems(worldAccess.getWorld(), blockPos, 0);
    }

    @Override
    public int getSlopeFindDistance(WorldView worldView) {
        return 4;
    }

    @Override
    public BlockState getLegacyBlockState(FluidState fluidState) {
        return Blocks.WATER.defaultState().set(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
    }

    @Override
    public boolean is(Fluid fluid) {
        return fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER;
    }

    @Override
    public int getLevelDrop(WorldView worldView) {
        return 1;
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 5;
    }

    public static class Flowing extends WaterFluid {
        @Override
        protected void buildStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.buildStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getLevel(FluidState fluidState) {
            return fluidState.get(LEVEL);
        }

        @Override
        public boolean isSource(FluidState fluidState) {
            return false;
        }

        @Override
        public boolean canBeReplaced(Fluid fluid, Direction direction) {
            return direction == Direction.DOWN;
        }
    }

    public static class Source extends WaterFluid {
        @Override
        public int getLevel(FluidState fluidState) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState fluidState) {
            return true;
        }

        @Override
        public boolean canBeReplaced(Fluid fluid, Direction direction) {
            return direction == Direction.DOWN && fluid != Fluids.FLOWING_WATER;
        }
    }
}

