package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FallingBlock extends Block {
    public static boolean fallImmediately;

    public FallingBlock() {
        super(Material.SAND);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    public FallingBlock(Material material) {
        super(material);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        world.scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        world.scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            this.tryFall(world, blockPos);
        }
    }

    private void tryFall(World world, BlockPos blockPos) {
        if (canFallThrough(world.getBlockState(blockPos.down())) && blockPos.getY() >= 0) {
            int i = 32;
            if (fallImmediately || !world.isAreaLoaded(blockPos.add(-32, -32, -32), blockPos.add(32, 32, 32))) {
                world.removeBlock(blockPos);
                BlockPos blockPos2 = blockPos.down();

                while (canFallThrough(world.getBlockState(blockPos2)) && blockPos2.getY() > 0) {
                    blockPos2 = blockPos2.down();
                }

                if (blockPos2.getY() > 0) {
                    world.setBlockState(blockPos2.up(), this.defaultState());
                }
            } else if (!world.isClient) {
                FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(
                    world, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, world.getBlockState(blockPos)
                );
                this.beforeStartFalling(fallingBlockEntity);
                world.addEntity(fallingBlockEntity);
            }
        }
    }

    protected void beforeStartFalling(FallingBlockEntity fallingBlockEntity) {
    }

    @Override
    public int getTickRate(World world) {
        return 2;
    }

    public static boolean canFallThrough(BlockState blockState) {
        Block block = blockState.getBlock();
        Material material = blockState.getMaterial();
        return block == Blocks.FIRE || material == Material.AIR || material == Material.WATER || material == Material.LAVA;
    }

    public void land(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
    }

    public void pop(World world, BlockPos blockPos) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (random.nextInt(16) == 0) {
            BlockPos blockPos2 = blockPos.down();
            if (canFallThrough(world.getBlockState(blockPos2))) {
                double d = blockPos.getX() + random.nextFloat();
                double e = blockPos.getY() - 0.05;
                double f = blockPos.getZ() + random.nextFloat();
                world.addParticle(new BlockParticleOptions(ParticleTypes.FALLING_DUST, blockState), d, e, f, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public int getParticleColor(BlockState blockState) {
        return -16777216;
    }
}

