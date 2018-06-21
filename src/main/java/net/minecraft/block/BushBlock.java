package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BushBlock extends PlantBlock {
    public static final EnumProperty<Half> HALF = net.minecraft.state.property.Properties.HALF;

    public BushBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(HALF, Half.LOWER));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        Half half = blockState.get(HALF);
        if (direction.getAxis() != Direction.Axis.Y
            || half == Half.LOWER != (direction == Direction.UP)
            || blockState2.getBlock() == this && blockState2.get(HALF) != half) {
            return half == Half.LOWER && direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)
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
        world.setBlockState(blockPos.up(), this.defaultState().set(HALF, Half.UPPER), 3);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(HALF) != Half.UPPER) {
            return super.canBePlaced(blockState, worldView, blockPos);
        }

        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        return blockState2.getBlock() == this && blockState2.get(HALF) == Half.LOWER;
    }

    public void place(WorldAccess worldAccess, BlockPos blockPos, int i) {
        worldAccess.setBlockState(blockPos, this.defaultState().set(HALF, Half.LOWER), i);
        worldAccess.setBlockState(blockPos.up(), this.defaultState().set(HALF, Half.UPPER), i);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, Blocks.AIR.defaultState(), blockEntity, itemStack);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        Half half = blockState.get(HALF);
        boolean bl = half == Half.LOWER;
        BlockPos blockPos2 = bl ? blockPos.up() : blockPos.down();
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this && blockState2.get(HALF) != half) {
            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 35);
            world.doEvent(playerEntity, 2001, blockPos2, Block.serialize(blockState2));
            if (!world.isClient && !playerEntity.isCreative()) {
                if (bl) {
                    this.dropItems(blockState, world, blockPos, playerEntity.getItemInMainHand());
                } else {
                    this.dropItems(blockState2, world, blockPos2, playerEntity.getItemInMainHand());
                }
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    protected void dropItems(BlockState blockState, World world, BlockPos blockPos, ItemStack itemStack) {
        blockState.dropItems(world, blockPos, 0);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return blockState.get(HALF) == Half.LOWER ? super.getDropItem(blockState, world, blockPos, i) : Items.AIR;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF);
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getSeed(BlockState blockState, BlockPos blockPos) {
        return MathHelper.hashCode(blockPos.getX(), blockPos.down(blockState.get(HALF) == Half.LOWER ? 0 : 1).getY(), blockPos.getZ());
    }
}

