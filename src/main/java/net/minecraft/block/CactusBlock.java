package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class CactusBlock extends Block {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_15;
    protected static final VoxelShape COLLISION_SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 15.0, 15.0);
    protected static final VoxelShape OUTLINE_SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    protected CactusBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        } else {
            BlockPos blockPos2 = blockPos.up();
            if (world.isAir(blockPos2)) {
                int i = 1;

                while (world.getBlockState(blockPos.down(i)).getBlock() == this) {
                    i++;
                }

                if (i < 3) {
                    int j = blockState.get(AGE);
                    if (j == 15) {
                        world.setBlockState(blockPos2, this.defaultState());
                        BlockState blockState2 = blockState.set(AGE, 0);
                        world.setBlockState(blockPos, blockState2, 4);
                        blockState2.neighborChanged(world, blockPos2, this, blockPos);
                    } else {
                        world.setBlockState(blockPos, blockState.set(AGE, j + 1), 4);
                    }
                }
            }
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return COLLISION_SHAPE;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return OUTLINE_SHAPE;
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
            Material material = blockState2.getMaterial();
            if (material.isSolid() || worldView.getFluidState(blockPos.offset(direction)).is(FluidTags.LAVA)) {
                return false;
            }
        }

        Block block = worldView.getBlockState(blockPos.down()).getBlock();
        return (block == Blocks.CACTUS || block == Blocks.SAND || block == Blocks.RED_SAND) && !worldView.getBlockState(blockPos.up()).getMaterial().isLiquid();
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        entity.takeDamage(DamageSource.CACTUS, 1.0F);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

