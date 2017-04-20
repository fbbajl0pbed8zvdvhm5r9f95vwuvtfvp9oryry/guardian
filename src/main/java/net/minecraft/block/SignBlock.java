package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SignBlock extends BlockWithBlockEntity {
    protected static final Box SHAPE = new Box(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);

    protected SignBlock() {
        super(Material.WOOD);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new SignBlockEntity();
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.SIGN;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.SIGN);
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof SignBlockEntity ? ((SignBlockEntity)blockEntity).onUse(playerEntity) : false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return !this.isNeighboringCactus(world, blockPos) && super.canBePlaced(world, blockPos);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

