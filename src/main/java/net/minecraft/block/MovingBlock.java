package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MovingBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = PistonHeadBlock.FACING;
    public static final EnumProperty<PistonHeadBlock.Type> TYPE = PistonHeadBlock.TYPE;

    public MovingBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonHeadBlock.Type.DEFAULT));
        this.setStrength(-1.0F);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return null;
    }

    public static BlockEntity createMovingBlockEntity(BlockState blockState, Direction direction, boolean bl, boolean bl2) {
        return new MovingBlockEntity(blockState, direction, bl, bl2);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof MovingBlockEntity) {
            ((MovingBlockEntity)blockEntity).finish();
        } else {
            super.onRemoved(world, blockPos, blockState);
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return false;
    }

    @Override
    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() instanceof PistonBaseBlock && blockState2.get(PistonBaseBlock.EXTENDED)) {
            world.removeBlock(blockPos2);
        }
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
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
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
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.AIR;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (!world.isClient) {
            MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(world, blockPos);
            if (movingBlockEntity != null) {
                BlockState blockState2 = movingBlockEntity.getMovedState();
                blockState2.getBlock().dropItems(world, blockPos, blockState2, 0);
            }
        }
    }

    @Nullable
    @Override
    public HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        return null;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            world.getBlockEntity(blockPos);
        }
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(worldView, blockPos);
        return movingBlockEntity == null ? null : movingBlockEntity.getShape(worldView, blockPos);
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(world, blockPos);
        if (movingBlockEntity != null) {
            movingBlockEntity.addCollisions(world, blockPos, box, list, entity);
        }
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(worldView, blockPos);
        return movingBlockEntity != null ? movingBlockEntity.getShape(worldView, blockPos) : FULL_BLOCK_SHAPE;
    }

    @Nullable
    private MovingBlockEntity getMovingBlockEntity(WorldView worldView, BlockPos blockPos) {
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
        return blockEntity instanceof MovingBlockEntity ? (MovingBlockEntity)blockEntity : null;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState()
            .set(FACING, PistonHeadBlock.getFacing(i))
            .set(TYPE, (i & 8) > 0 ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT);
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
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(TYPE) == PistonHeadBlock.Type.STICKY) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TYPE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

