package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PlantBlock extends Block {
    protected static final Box SHAPE = new Box(0.3F, 0.0, 0.3F, 0.7F, 0.6F, 0.7F);

    protected PlantBlock() {
        this(Material.PLANT);
    }

    protected PlantBlock(Material material) {
        this(material, material.getColor());
    }

    protected PlantBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) && this.canBePlacedOn(world.getBlockState(blockPos.down()));
    }

    protected boolean canBePlacedOn(BlockState blockState) {
        return blockState.getBlock() == Blocks.GRASS || blockState.getBlock() == Blocks.DIRT || blockState.getBlock() == Blocks.FARMLAND;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
        this.canSurviveOrBreak(world, blockPos, blockState);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.canSurviveOrBreak(world, blockPos, blockState);
    }

    protected void canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.canSurvive(world, blockPos, blockState)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
        }
    }

    public boolean canSurvive(World world, BlockPos blockPos, BlockState blockState) {
        return this.canBePlacedOn(world.getBlockState(blockPos.down()));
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
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

