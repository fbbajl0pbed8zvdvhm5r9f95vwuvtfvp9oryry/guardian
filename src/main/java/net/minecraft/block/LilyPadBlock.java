package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LilyPadBlock extends PlantBlock {
    protected LilyPadBlock() {
        float f = 0.5F;
        float g = 0.015625F;
        this.setShape(new Box(0.5F - f, 0.0, 0.5F - f, 0.5F + f, g, 0.5F + f));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, Entity entity) {
        if (entity == null || !(entity instanceof BoatEntity)) {
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        return blockState.getShape().move(blockPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 7455580;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        return 7455580;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        return 2129968;
    }

    @Override
    protected boolean canBePlacedOn(Block block) {
        return block == Blocks.WATER;
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            BlockState blockState2 = world.getBlockState(blockPos.down());
            return blockState2.getMaterial() == Material.WATER && blockState2.get(LiquidBlock.LEVEL) == 0;
        } else {
            return false;
        }
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }
}

