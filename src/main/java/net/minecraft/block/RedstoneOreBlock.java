package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class RedstoneOreBlock extends Block {
    private final boolean lit;

    public RedstoneOreBlock(boolean bl) {
        super(Material.STONE);
        if (bl) {
            this.setTicksRandomly(true);
        }

        this.lit = bl;
    }

    @Override
    public int getTickRate(World world) {
        return 30;
    }

    @Override
    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.interact(world, blockPos);
        super.startMining(world, blockPos, playerEntity);
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        this.interact(world, blockPos);
        super.onSteppedOn(world, blockPos, entity);
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        @Nullable ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        this.interact(world, blockPos);
        return super.use(world, blockPos, blockState, playerEntity, interactionHand, itemStack, direction, f, g, h);
    }

    private void interact(World world, BlockPos blockPos) {
        this.addParticles(world, blockPos);
        if (this == Blocks.REDSTONE_ORE) {
            world.setBlockState(blockPos, Blocks.LIT_REDSTONE_ORE.defaultState());
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (this == Blocks.LIT_REDSTONE_ORE) {
            world.setBlockState(blockPos, Blocks.REDSTONE_ORE.defaultState());
        }
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.REDSTONE;
    }

    @Override
    public int getDropCount(int i, Random random) {
        return this.getBaseDropCount(random) + random.nextInt(i + 1);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 4 + random.nextInt(2);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        super.dropItems(world, blockPos, blockState, f, i);
        if (this.getDropItem(blockState, world.random, i) != Item.byBlock(this)) {
            int j = 1 + world.random.nextInt(5);
            this.dropXp(world, blockPos, j);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (this.lit) {
            this.addParticles(world, blockPos);
        }
    }

    private void addParticles(World world, BlockPos blockPos) {
        Random random = world.random;
        double d = 0.0625;

        for (int i = 0; i < 6; i++) {
            double e = blockPos.getX() + random.nextFloat();
            double f = blockPos.getY() + random.nextFloat();
            double g = blockPos.getZ() + random.nextFloat();
            if (i == 0 && !world.getBlockState(blockPos.up()).isSolidRender()) {
                f = blockPos.getY() + 0.0625 + 1.0;
            }

            if (i == 1 && !world.getBlockState(blockPos.down()).isSolidRender()) {
                f = blockPos.getY() - 0.0625;
            }

            if (i == 2 && !world.getBlockState(blockPos.south()).isSolidRender()) {
                g = blockPos.getZ() + 0.0625 + 1.0;
            }

            if (i == 3 && !world.getBlockState(blockPos.north()).isSolidRender()) {
                g = blockPos.getZ() - 0.0625;
            }

            if (i == 4 && !world.getBlockState(blockPos.east()).isSolidRender()) {
                e = blockPos.getX() + 0.0625 + 1.0;
            }

            if (i == 5 && !world.getBlockState(blockPos.west()).isSolidRender()) {
                e = blockPos.getX() - 0.0625;
            }

            if (e < blockPos.getX() || e > blockPos.getX() + 1 || f < 0.0 || f > blockPos.getY() + 1 || g < blockPos.getZ() || g > blockPos.getZ() + 1) {
                world.addParticle(ParticleType.REDSTONE, e, f, g, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(Blocks.REDSTONE_ORE);
    }

    @Nullable
    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Item.byBlock(Blocks.REDSTONE_ORE), 1, this.getDropItemMetadata(blockState));
    }
}

