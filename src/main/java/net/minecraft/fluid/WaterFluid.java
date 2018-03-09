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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class WaterFluid implements Fluid {
    @Override
    public FluidState createState(int i, boolean bl, boolean bl2) {
        return new FluidState(this, i, bl, bl2);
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
    public int m_04813085(WorldAccess worldAccess) {
        return 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
        if (!fluidState.isFalling() && !fluidState.isSource()) {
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
                world.addGlobalParticle(ParticleTypes.CURRENT_DOWN, blockPos.getX() + 0.3, blockPos.getY() + 0.8, blockPos.getZ() + 0.3, 0.0, 0.0, 0.0);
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
    public BlockState getLegacyBlockState(FluidState fluidState) {
        return Blocks.WATER.defaultState().set(LiquidBlock.LEVEL, LiquidBlock.getLiquidState(fluidState));
    }

    @Override
    public int m_11029529(WorldAccess worldAccess) {
        return 1;
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        return 5;
    }

    @Override
    public boolean canBeReplaced(Fluid fluid) {
        return false;
    }
}

