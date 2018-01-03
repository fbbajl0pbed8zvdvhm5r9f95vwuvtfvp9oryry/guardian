package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class BannerBlock extends BlockWithBlockEntity {
    private final DyeColor color;

    protected BannerBlock(DyeColor dyeColor) {
        super(Material.WOOD, Material.WOOD.getColor(), false);
        this.color = dyeColor;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new BannerBlockEntity(this.color);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.WHITE_BANNER;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof BannerBlockEntity ? ((BannerBlockEntity)blockEntity).getPickItem() : super.getPickItem(world, blockPos, blockState);
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        dropItem(world, blockPos, this.getPickItem(world, blockPos, blockState));
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (blockEntity instanceof BannerBlockEntity) {
            dropItem(world, blockPos, ((BannerBlockEntity)blockEntity).getPickItem());
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, null, itemStack);
        }
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BannerBlockEntity) {
            ((BannerBlockEntity)blockEntity).set(itemStack, this.color);
        }
    }

    public DyeColor getColor() {
        return this.color;
    }
}

