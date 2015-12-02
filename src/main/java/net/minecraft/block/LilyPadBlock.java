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
    protected static final Box SHAPE = new Box(0.0625, 0.0, 0.0625, 1.0, 0.05859375, 0.9375);

    protected LilyPadBlock() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, Entity entity) {
        if (!(entity instanceof BoatEntity)) {
            addCollision(blockPos, box, list, SHAPE);
        }
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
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
    protected boolean canBePlacedOn(BlockState blockState) {
        return blockState.getBlock() == Blocks.WATER || blockState.getMaterial() == Material.ICE;
    }

    @Override
    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            BlockState blockState2 = world.getBlockState(blockPos.down());
            Material material = blockState2.getMaterial();
            return material == Material.WATER && blockState2.get(LiquidBlock.LEVEL) == 0 || material == Material.ICE;
        } else {
            return false;
        }
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }
}

