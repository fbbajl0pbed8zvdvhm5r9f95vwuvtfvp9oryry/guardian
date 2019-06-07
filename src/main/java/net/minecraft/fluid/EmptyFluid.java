package net.minecraft.fluid;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;

public class EmptyFluid extends Fluid {
    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    @Override
    public Item asItem() {
        return Items.AIR;
    }

    @Override
    public boolean canBeReplaced(FluidState fluidState, BlockView blockView, BlockPos blockPos, Fluid fluid, Direction direction) {
        return true;
    }

    @Override
    public Vec3d getFlow(BlockView blockView, BlockPos blockPos, FluidState fluidState) {
        return Vec3d.ZERO;
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 0;
    }

    @Override
    protected boolean isEmpty() {
        return true;
    }

    @Override
    protected float getBlastResistance() {
        return 0.0F;
    }

    @Override
    public float getHeight(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return 0.0F;
    }

    @Override
    public float m_78356736(FluidState fluidState) {
        return 0.0F;
    }

    @Override
    protected BlockState getLegacyBlockState(FluidState fluidState) {
        return Blocks.AIR.defaultState();
    }

    @Override
    public boolean isSource(FluidState fluidState) {
        return false;
    }

    @Override
    public int getLevel(FluidState fluidState) {
        return 0;
    }

    @Override
    public VoxelShape m_42859791(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }
}

