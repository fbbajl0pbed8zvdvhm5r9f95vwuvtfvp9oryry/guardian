package net.minecraft.block;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.PistonType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;

public class MovingBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = PistonHeadBlock.FACING;
    public static final EnumProperty<PistonType> TYPE = PistonHeadBlock.TYPE;

    public MovingBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonType.NORMAL));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return null;
    }

    public static BlockEntity createMovingBlockEntity(BlockState blockState, Direction direction, boolean bl, boolean bl2) {
        return new MovingBlockEntity(blockState, direction, bl, bl2);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof MovingBlockEntity) {
                ((MovingBlockEntity)blockEntity).finish();
            } else {
                super.onRemoved(blockState, world, blockPos, blockState2, bl);
            }
        }
    }

    @Override
    public void onBroken(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
        BlockState blockState2 = worldAccess.getBlockState(blockPos2);
        if (blockState2.getBlock() instanceof PistonBaseBlock && blockState2.get(PistonBaseBlock.EXTENDED)) {
            worldAccess.removeBlock(blockPos2);
        }
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!world.isClient && world.getBlockEntity(blockPos) == null) {
            world.removeBlock(blockPos);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public List<ItemStack> getDropItems(BlockState blockState, LootContext.Builder builder) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(builder.getWorld(), builder.getParameter(LootContextParameters.POSITION));
        return movingBlockEntity == null ? Collections.emptyList() : movingBlockEntity.getMovedState().getDropItems(builder);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(blockView, blockPos);
        return movingBlockEntity != null ? movingBlockEntity.getCollisionShape(blockView, blockPos) : VoxelShapes.empty();
    }

    @Nullable
    private MovingBlockEntity getMovingBlockEntity(BlockView blockView, BlockPos blockPos) {
        BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
        return blockEntity instanceof MovingBlockEntity ? (MovingBlockEntity)blockEntity : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TYPE);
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

