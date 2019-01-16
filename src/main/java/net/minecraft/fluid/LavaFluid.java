package net.minecraft.fluid;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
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
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class LavaFluid extends FlowingFluid {
    @Override
    public Fluid asFlowing() {
        return Fluids.FLOWING_LAVA;
    }

    @Override
    public Fluid asSource() {
        return Fluids.LAVA;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    @Override
    public Item asItem() {
        return Items.LAVA_BUCKET;
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
        if (world.getGameRules().getBoolean("doFireTick")) {
            int i = random.nextInt(3);
            if (i > 0) {
                BlockPos blockPos2 = blockPos;

                for (int j = 0; j < i; j++) {
                    blockPos2 = blockPos2.add(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                    if (!world.isLoaded(blockPos2)) {
                        return;
                    }

                    BlockState blockState = world.getBlockState(blockPos2);
                    if (blockState.isAir()) {
                        if (this.hasFlammableNeighbor(world, blockPos2)) {
                            world.setBlockState(blockPos2, Blocks.FIRE.defaultState());
                            return;
                        }
                    } else if (blockState.getMaterial().blocksMovement()) {
                        return;
                    }
                }
            } else {
                for (int k = 0; k < 3; k++) {
                    BlockPos blockPos3 = blockPos.add(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                    if (!world.isLoaded(blockPos3)) {
                        return;
                    }

                    if (world.isAir(blockPos3.up()) && this.isFlammable(world, blockPos3)) {
                        world.setBlockState(blockPos3.up(), Blocks.FIRE.defaultState());
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
        BlockPos blockPos2 = blockPos.up();
        if (world.getBlockState(blockPos2).isAir() && !world.getBlockState(blockPos2).isSolidRender(world, blockPos2)) {
            if (random.nextInt(100) == 0) {
                double d = blockPos.getX() + random.nextFloat();
                double e = blockPos.getY() + 1;
                double f = blockPos.getZ() + random.nextFloat();
                world.addParticle(ParticleTypes.LAVA, d, e, f, 0.0, 0.0, 0.0);
                world.playSound(
                    d, e, f, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false
                );
            }

            if (random.nextInt(200) == 0) {
                world.playSound(
                    blockPos.getX(),
                    blockPos.getY(),
                    blockPos.getZ(),
                    SoundEvents.BLOCK_LAVA_AMBIENT,
                    SoundCategory.BLOCKS,
                    0.2F + random.nextFloat() * 0.2F,
                    0.9F + random.nextFloat() * 0.15F,
                    false
                );
            }
        }
    }

    private boolean hasFlammableNeighbor(WorldView worldView, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (this.isFlammable(worldView, blockPos.offset(direction))) {
                return true;
            }
        }

        return false;
    }

    private boolean isFlammable(WorldView worldView, BlockPos blockPos) {
        return blockPos.getY() >= 0 && blockPos.getY() < 256 && !worldView.isChunkLoaded(blockPos)
            ? false
            : worldView.getBlockState(blockPos).getMaterial().isFlammable();
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    @Override
    public ParticleOptions getDripParticle() {
        return ParticleTypes.DRIPPING_LAVA;
    }

    @Override
    protected void beforeBreakBlock(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        this.fizz(worldAccess, blockPos);
    }

    @Override
    public int getSlopeFindDistance(WorldView worldView) {
        return worldView.getDimension().yeetsWater() ? 4 : 2;
    }

    @Override
    public BlockState getLegacyBlockState(FluidState fluidState) {
        return Blocks.LAVA.defaultState().set(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
    }

    @Override
    public boolean is(Fluid fluid) {
        return fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA;
    }

    @Override
    public int getLevelDrop(WorldView worldView) {
        return worldView.getDimension().yeetsWater() ? 1 : 2;
    }

    @Override
    public boolean canBeReplaced(FluidState fluidState, BlockView blockView, BlockPos blockPos, Fluid fluid, Direction direction) {
        return fluidState.getHeight(blockView, blockPos) >= 0.44444445F && fluid.is(FluidTags.WATER);
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return worldView.getDimension().hasCeiling() ? 10 : 30;
    }

    @Override
    public int getSpreadDelay(World world, BlockPos blockPos, FluidState fluidState, FluidState fluidState2) {
        int i = this.getTickRate(world);
        if (!fluidState.isEmpty()
            && !fluidState2.isEmpty()
            && !fluidState.get(FALLING)
            && !fluidState2.get(FALLING)
            && fluidState2.getHeight(world, blockPos) > fluidState.getHeight(world, blockPos)
            && world.getRandom().nextInt(4) != 0) {
            i *= 4;
        }

        return i;
    }

    protected void fizz(WorldAccess worldAccess, BlockPos blockPos) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        worldAccess.playSound(
            null,
            blockPos,
            SoundEvents.BLOCK_LAVA_EXTINGUISH,
            SoundCategory.BLOCKS,
            0.5F,
            2.6F + (worldAccess.getRandom().nextFloat() - worldAccess.getRandom().nextFloat()) * 0.8F
        );

        for (int i = 0; i < 8; i++) {
            worldAccess.addParticle(ParticleTypes.LARGE_SMOKE, d + Math.random(), e + 1.2, f + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected boolean canConvertToSource() {
        return false;
    }

    @Override
    protected void spreadTo(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Direction direction, FluidState fluidState) {
        if (direction == Direction.DOWN) {
            FluidState fluidState2 = worldAccess.getFluidState(blockPos);
            if (this.is(FluidTags.LAVA) && fluidState2.is(FluidTags.WATER)) {
                if (blockState.getBlock() instanceof LiquidBlock) {
                    worldAccess.setBlockState(blockPos, Blocks.STONE.defaultState(), 3);
                }

                this.fizz(worldAccess, blockPos);
                return;
            }
        }

        super.spreadTo(worldAccess, blockPos, blockState, direction, fluidState);
    }

    @Override
    protected boolean ticksRandomly() {
        return true;
    }

    @Override
    protected float getBlastResistance() {
        return 100.0F;
    }

    public static class Flowing extends LavaFluid {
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
    }

    public static class Source extends LavaFluid {
        @Override
        public int getLevel(FluidState fluidState) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState fluidState) {
            return true;
        }
    }
}

