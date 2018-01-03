package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DeadBushBlock extends PlantBlock {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.099999994F, 0.0, 0.099999994F, 0.9F, 0.8F, 0.9F);

    protected DeadBushBlock() {
        super(Material.REPLACEABLE_PLANT, MapColor.WOOD);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = blockState.getBlock();
        return block == Blocks.SAND
            || block == Blocks.RED_SAND
            || block == Blocks.HARDENED_CLAY
            || block == Blocks.WHITE_TERRACOTTA
            || block == Blocks.ORANGE_TERRACOTTA
            || block == Blocks.MAGENTA_TERRACOTTA
            || block == Blocks.LIGHT_BLUE_TERRACOTTA
            || block == Blocks.YELLOW_TERRACOTTA
            || block == Blocks.LIME_TERRACOTTA
            || block == Blocks.PINK_TERRACOTTA
            || block == Blocks.GRAY_TERRACOTTA
            || block == Blocks.LIGHT_GRAY_TERRACOTTA
            || block == Blocks.CYAN_TERRACOTTA
            || block == Blocks.PURPLE_TERRACOTTA
            || block == Blocks.BLUE_TERRACOTTA
            || block == Blocks.BROWN_TERRACOTTA
            || block == Blocks.GREEN_TERRACOTTA
            || block == Blocks.RED_TERRACOTTA
            || block == Blocks.BLACK_TERRACOTTA
            || block == Blocks.DIRT
            || block == Blocks.COARSE_DIRT
            || block == Blocks.PODZOL;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return random.nextInt(3);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.STICK;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        boolean bl = !world.isClient && itemStack.getItem() == Items.SHEARS;
        if (bl) {
            dropItem(world, blockPos, new ItemStack(Blocks.DEADBUSH));
        }

        super.afterMinedByPlayer(world, playerEntity, blockPos, bl ? Blocks.AIR.defaultState() : blockState, blockEntity, itemStack);
    }
}

