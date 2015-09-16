package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DragonEggBlock extends Block {
    protected static final Box SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 1.0, 0.9375);

    public DragonEggBlock() {
        super(Material.EGG, MapColor.BLACK);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        world.scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        world.scheduleTick(blockPos, this, this.getTickRate(world));
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.tryFall(world, blockPos);
    }

    private void tryFall(World world, BlockPos blockPos) {
        if (FallingBlock.canFallThrough(world.getBlockState(blockPos.down())) && blockPos.getY() >= 0) {
            int i = 32;
            if (!FallingBlock.fallImmediately && world.isAreaLoaded(blockPos.add(-i, -i, -i), blockPos.add(i, i, i))) {
                world.addEntity(new FallingBlockEntity(world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, this.defaultState()));
            } else {
                world.removeBlock(blockPos);
                BlockPos blockPos2 = blockPos;

                while (FallingBlock.canFallThrough(world.getBlockState(blockPos2)) && blockPos2.getY() > 0) {
                    blockPos2 = blockPos2.down();
                }

                if (blockPos2.getY() > 0) {
                    world.setBlockState(blockPos2, this.defaultState(), 2);
                }
            }
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        this.tryTeleport(world, blockPos);
        return true;
    }

    @Override
    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.tryTeleport(world, blockPos);
    }

    private void tryTeleport(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this) {
            for (int i = 0; i < 1000; i++) {
                BlockPos blockPos2 = blockPos.add(
                    world.random.nextInt(16) - world.random.nextInt(16),
                    world.random.nextInt(8) - world.random.nextInt(8),
                    world.random.nextInt(16) - world.random.nextInt(16)
                );
                if (world.getBlockState(blockPos2).getBlock().material == Material.AIR) {
                    if (world.isClient) {
                        for (int j = 0; j < 128; j++) {
                            double d = world.random.nextDouble();
                            float f = (world.random.nextFloat() - 0.5F) * 0.2F;
                            float g = (world.random.nextFloat() - 0.5F) * 0.2F;
                            float h = (world.random.nextFloat() - 0.5F) * 0.2F;
                            double e = blockPos2.getX() + (blockPos.getX() - blockPos2.getX()) * d + (world.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            double k = blockPos2.getY() + (blockPos.getY() - blockPos2.getY()) * d + world.random.nextDouble() * 1.0 - 0.5;
                            double l = blockPos2.getZ() + (blockPos.getZ() - blockPos2.getZ()) * d + (world.random.nextDouble() - 0.5) * 1.0 + 0.5;
                            world.addParticle(ParticleType.PORTAL, e, k, l, f, g, h);
                        }
                    } else {
                        world.setBlockState(blockPos2, blockState, 2);
                        world.removeBlock(blockPos);
                    }

                    return;
                }
            }
        }
    }

    @Override
    public int getTickRate(World world) {
        return 5;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }
}

