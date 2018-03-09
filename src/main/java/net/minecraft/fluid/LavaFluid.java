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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class LavaFluid implements Fluid {
    @Override
    public FluidState createState(int i, boolean bl, boolean bl2) {
        return new FluidState(this, i, bl, bl2);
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

    private boolean hasFlammableNeighbor(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (this.isFlammable(world, blockPos.offset(direction))) {
                return true;
            }
        }

        return false;
    }

    private boolean isFlammable(World world, BlockPos blockPos) {
        return blockPos.getY() >= 0 && blockPos.getY() < 256 && !world.isChunkLoaded(blockPos)
            ? false
            : world.getBlockState(blockPos).getMaterial().isFlammable();
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    @Override
    public ParticleOptions getDripParticle() {
        return ParticleTypes.DRIPPING_LAVA;
    }

    @Override
    public int m_04813085(WorldAccess worldAccess) {
        return worldAccess.getDimension().yeetsWater() ? 4 : 2;
    }

    @Override
    public BlockState getLegacyBlockState(FluidState fluidState) {
        return Blocks.LAVA.defaultState().set(LiquidBlock.LEVEL, LiquidBlock.getLiquidState(fluidState));
    }

    @Override
    public int m_11029529(WorldAccess worldAccess) {
        return worldAccess.getDimension().yeetsWater() ? 1 : 2;
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        return worldAccess.getDimension().hasCeiling() ? 10 : 30;
    }

    @Override
    public boolean canBeReplaced(Fluid fluid) {
        return fluid == Fluids.EMPTY;
    }
}

