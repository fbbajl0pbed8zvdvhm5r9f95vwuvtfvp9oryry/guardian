package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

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

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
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
}

