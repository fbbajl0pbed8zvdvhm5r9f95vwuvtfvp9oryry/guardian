package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

public class EndPortalBlock extends BlockWithBlockEntity {
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);

    protected EndPortalBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new EndPortalBlockEntity();
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient
            && !entity.isRiding()
            && !entity.hasPassengers()
            && entity.canUsePortals()
            && VoxelShapes.overlap(
                VoxelShapes.block(entity.getShape().moved(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ())),
                blockState.getShape(world, blockPos),
                BooleanOp.AND
            )) {
            entity.changeDimension(DimensionType.THE_END);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        double d = blockPos.getX() + random.nextFloat();
        double e = blockPos.getY() + 0.8F;
        double f = blockPos.getZ() + random.nextFloat();
        double g = 0.0;
        double h = 0.0;
        double i = 0.0;
        world.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
    }

    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

