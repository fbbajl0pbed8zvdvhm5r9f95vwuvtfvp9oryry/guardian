package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LilyPadBlock extends PlantBlock {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0625, 0.0, 0.0625, 0.9375, 0.09375, 0.9375);

    protected LilyPadBlock() {
        super(Material.PLANT, Material.PLANT.getColor(), true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        super.onEntityCollision(blockState, world, blockPos, entity);
        if (entity instanceof BoatEntity) {
            world.breakBlock(new BlockPos(blockPos), true);
        }
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Material material = blockState.getMaterial();
        return material == Material.WATER && blockState.get(LiquidBlock.LEVEL) == 0 || material == Material.ICE;
    }
}

