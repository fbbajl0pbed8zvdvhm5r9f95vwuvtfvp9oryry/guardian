package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AirBlock extends Block {
    protected AirBlock() {
        super(Material.AIR);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canRayTrace(BlockState blockState, boolean bl) {
        return false;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
    }

    @Override
    public boolean canBeReplaced(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

