package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class BlockWithBlockEntity extends Block implements BlockEntityProvider {
    protected BlockWithBlockEntity(Material material) {
        this(material, material.getColor());
    }

    protected BlockWithBlockEntity(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.hasBlockEntity = true;
    }

    protected boolean isNeighboringCactus(World world, BlockPos blockPos, Direction direction) {
        return world.getBlockState(blockPos.offset(direction)).getMaterial() == Material.CACTUS;
    }

    protected boolean isNeighboringCactus(World world, BlockPos blockPos) {
        return this.isNeighboringCactus(world, blockPos, Direction.NORTH)
            || this.isNeighboringCactus(world, blockPos, Direction.SOUTH)
            || this.isNeighboringCactus(world, blockPos, Direction.WEST)
            || this.isNeighboringCactus(world, blockPos, Direction.EAST);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        world.removeBlockEntity(blockPos);
    }

    @Override
    public boolean doEvent(World world, BlockPos blockPos, BlockState blockState, int i, int j) {
        super.doEvent(world, blockPos, blockState, i, j);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity == null ? false : blockEntity.doEvent(i, j);
    }
}

