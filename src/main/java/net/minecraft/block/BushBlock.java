package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BushBlock extends PlantBlock {
    public static final EnumProperty<BushBlock.Half> HALF = EnumProperty.of("half", BushBlock.Half.class);

    public BushBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(HALF, BushBlock.Half.LOWER));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        BushBlock.Half half = blockState.get(HALF);
        if (direction.getAxis() != Direction.Axis.Y
            || half == BushBlock.Half.LOWER != (direction == Direction.UP)
            || blockState2.getBlock() == this && blockState2.get(HALF) != half) {
            return half == BushBlock.Half.LOWER && direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)
                ? Blocks.AIR.defaultState()
                : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        } else {
            return Blocks.AIR.defaultState();
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        return blockPos.getY() < 255 && blockPlaceContext.getWorld().getBlockState(blockPos.up()).canBeReplaced(blockPlaceContext)
            ? super.getPlacementState(blockPlaceContext)
            : null;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos.up(), this.defaultState().set(HALF, BushBlock.Half.UPPER), 3);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(HALF) != BushBlock.Half.UPPER) {
            return super.canBePlaced(blockState, worldView, blockPos);
        }

        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        return blockState2.getBlock() == this && blockState2.get(HALF) == BushBlock.Half.LOWER;
    }

    public void place(WorldAccess worldAccess, BlockPos blockPos, int i) {
        worldAccess.setBlockState(blockPos, this.defaultState().set(HALF, BushBlock.Half.LOWER), i);
        worldAccess.setBlockState(blockPos.up(), this.defaultState().set(HALF, BushBlock.Half.UPPER), i);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, Blocks.AIR.defaultState(), blockEntity, itemStack);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        BushBlock.Half half = blockState.get(HALF);
        boolean bl = half == BushBlock.Half.LOWER;
        BlockPos blockPos2 = bl ? blockPos.up() : blockPos.down();
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this && blockState2.get(HALF) != half) {
            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 19);
            world.doEvent(playerEntity, 2001, blockPos2, Block.serialize(blockState2));
            if (!world.isClient && !playerEntity.isCreative()) {
                this.dropItems(bl ? blockState : blockState2, world, bl ? blockPos : blockPos2, playerEntity.getItemInMainHand());
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    protected void dropItems(BlockState blockState, World world, BlockPos blockPos, ItemStack itemStack) {
        blockState.dropItems(world, blockPos, 0);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return blockState.get(HALF) == BushBlock.Half.LOWER ? super.getDropItem(blockState, world, blockPos, i) : Items.AIR;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF);
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }

    public enum Half implements StringSerializable {
        UPPER,
        LOWER;

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this == UPPER ? "upper" : "lower";
        }
    }
}

