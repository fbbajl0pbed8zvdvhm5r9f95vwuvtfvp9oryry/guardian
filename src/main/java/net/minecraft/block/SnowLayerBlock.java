package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SnowLayerBlock extends Block {
    public static final IntegerProperty LAYERS = IntegerProperty.of("layers", 1, 8);
    protected static final VoxelShape[] SHAPES = new VoxelShape[]{
        VoxelShapes.empty(),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.125, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.25, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.375, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.625, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.75, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.875, 1.0),
        VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
    };

    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setDefaultState(this.stateDefinition.any().set(LAYERS, 1));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(LAYERS) < 5;
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(LAYERS) == 8;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(LAYERS)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(LAYERS) - 1];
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
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        Block block = blockState2.getBlock();
        if (block != Blocks.ICE && block != Blocks.PACKED_ICE && block != Blocks.BARRIER) {
            FaceShape faceShape = blockState2.getFaceShape(world, blockPos.down(), Direction.UP);
            return faceShape == FaceShape.SOLID || blockState2.getMaterial() == Material.LEAVES || block == this && blockState2.get(LAYERS) == 8;
        } else {
            return false;
        }
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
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
            if (i <= 8) {
                return blockState.set(LAYERS, i + 1);
            }
        }

        return super.getPlacementState(blockPlaceContext);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LAYERS);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

