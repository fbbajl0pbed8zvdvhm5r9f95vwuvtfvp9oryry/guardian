package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CobwebBlock extends Block {
    public CobwebBlock() {
        super(Material.COBWEB);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        entity.onCobwebCollision();
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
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

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.STRING;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.blockMined(this));
            dropItem(world, blockPos, new ItemStack(Item.byBlock(this), 1));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

