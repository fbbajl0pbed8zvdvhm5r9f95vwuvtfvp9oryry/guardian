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
        this.setShape(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, g, 0.5F + f);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        if (entity == null || !(entity instanceof BoatEntity)) {
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        }
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return new Box(
            blockPos.getX() + this.minX,
            blockPos.getY() + this.minY,
            blockPos.getZ() + this.minZ,
            blockPos.getX() + this.maxX,
            blockPos.getY() + this.maxY,
            blockPos.getZ() + this.maxZ
        );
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
            return blockState2.getBlock().getMaterial() == Material.WATER && blockState2.get(LiquidBlock.LEVEL) == 0;
        } else {
            return false;
        }
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }
}

