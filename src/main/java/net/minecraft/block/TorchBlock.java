package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TorchBlock extends Block {
    protected static final VoxelShape FLOOR_SHAPE = VoxelShapes.block(0.4F, 0.0, 0.4F, 0.6F, 0.6F, 0.6F);

    protected TorchBlock() {
        super(Material.DECORATION, false);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FLOOR_SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.DOWN && !this.canBePlaced(blockState, world, blockPos) ? Blocks.AIR.defaultState() : blockState;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        Block block = blockState2.getBlock();
        boolean bl = block instanceof FenceBlock
            || block instanceof StainedGlassBlock
            || block == Blocks.GLASS
            || block == Blocks.COBBLESTONE_WALL
            || block == Blocks.MOSSY_COBBLESTONE_WALL
            || blockState2.isFullBlock();
        boolean bl2 = block == Blocks.END_GATEWAY || block == Blocks.LIT_PUMPKIN;
        return bl && !bl2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        double d = blockPos.getX() + 0.5;
        double e = blockPos.getY() + 0.7;
        double f = blockPos.getZ() + 0.5;
        world.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
        world.addParticle(ParticleTypes.FLAME, d, e, f, 0.0, 0.0, 0.0);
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

