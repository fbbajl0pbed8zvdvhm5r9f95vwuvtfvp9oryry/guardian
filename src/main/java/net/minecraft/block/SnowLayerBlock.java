package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SnowLayerBlock extends Block {
    public static final IntegerProperty LAYERS = net.minecraft.state.property.Properties.LAYERS;
    protected static final VoxelShape[] SHAPES = new VoxelShape[]{
        VoxelShapes.empty(),
        Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    };

    protected SnowLayerBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(LAYERS, 1));
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        switch (entityNavigationType) {
            case LAND:
                return blockState.get(LAYERS) < 5;
            case WATER:
                return false;
            case AIR:
                return false;
            default:
                return false;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return blockState.get(LAYERS) == 8;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES[blockState.get(LAYERS)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES[blockState.get(LAYERS) - 1];
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        Block block = blockState2.getBlock();
        if (block != Blocks.ICE && block != Blocks.PACKED_ICE && block != Blocks.BARRIER) {
            FaceShape faceShape = blockState2.getFaceShape(worldView, blockPos.down(), Direction.UP);
            return faceShape == FaceShape.SOLID || blockState2.is(BlockTags.LEAVES) || block == this && blockState2.get(LAYERS) == 8;
        } else {
            return false;
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        Integer integer = blockState.get(LAYERS);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, itemStack) > 0) {
            if (integer == 8) {
                dropItem(world, blockPos, new ItemStack(Blocks.SNOW));
            } else {
                for (int i = 0; i < integer; i++) {
                    dropItem(world, blockPos, this.getSilkTouchDrop(blockState));
                }
            }
        } else {
            dropItem(world, blockPos, new ItemStack(Items.SNOWBALL, integer));
        }

        world.removeBlock(blockPos);
        playerEntity.incrementStat(Stats.MINED.get(this));
        playerEntity.addFatigue(0.005F);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.getLight(LightType.BLOCK, blockPos) > 11) {
            blockState.dropItems(world, blockPos, 0);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        int i = blockState.get(LAYERS);
        if (blockPlaceContext.getItem().getItem() != this.asItem() || i >= 8) {
            return i == 1;
        } else {
            return blockPlaceContext.canReplace() ? blockPlaceContext.getFace() == Direction.UP : true;
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        if (blockState.getBlock() == this) {
            int i = blockState.get(LAYERS);
            return blockState.set(LAYERS, Math.min(8, i + 1));
        } else {
            return super.getPlacementState(blockPlaceContext);
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

