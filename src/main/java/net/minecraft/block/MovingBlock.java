package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
        ItemStack itemStack,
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
        return null;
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

    @Override
    public HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        return null;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            world.getBlockEntity(blockPos);
        }
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(world, blockPos);
        if (movingBlockEntity == null) {
            return null;
        }

        float f = movingBlockEntity.getProgress(0.0F);
        if (movingBlockEntity.isExtending()) {
            f = 1.0F - f;
        }

        return this.getCollisionShape(world, blockPos, movingBlockEntity.getMovedState(), f, movingBlockEntity.getFacing());
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        MovingBlockEntity movingBlockEntity = this.getMovingBlockEntity(worldView, blockPos);
        if (movingBlockEntity != null) {
            BlockState blockState = movingBlockEntity.getMovedState();
            Block block = blockState.getBlock();
            if (block == this || blockState.getMaterial() == Material.AIR) {
                return;
            }

            float f = movingBlockEntity.getProgress(0.0F);
            if (movingBlockEntity.isExtending()) {
                f = 1.0F - f;
            }

            if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
                f = 0.0F;
            }

            Direction direction = movingBlockEntity.getFacing();

            double d;
            double e;
            double g;
            double h;
            double i;
            double j;
            try {
                blockState.getBlock().updateShape(worldView, blockPos);
                Box box = blockState.getShape();
                d = box.minX;
                e = box.minY;
                g = box.minZ;
                h = box.maxX;
                i = box.maxY;
                j = box.maxZ;
            } catch (RuntimeException runtimeException) {
                d = 0.0;
                e = 0.0;
                g = 0.0;
                h = 1.0;
                i = 1.0;
                j = 1.0;
            }

            Box box2 = new Box(
                d - direction.getOffsetX() * f,
                e - direction.getOffsetY() * f,
                g - direction.getOffsetZ() * f,
                h - direction.getOffsetX() * f,
                i - direction.getOffsetY() * f,
                j - direction.getOffsetZ() * f
            );
            this.setShape(box2);
        }
    }

    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState, float f, Direction direction) {
        if (blockState.getBlock() != this && blockState.getMaterial() != Material.AIR) {
            Box box = blockState.getCollisionShape(world, blockPos);
            if (box == null) {
                return null;
            }

            double d = box.minX;
            double e = box.minY;
            double g = box.minZ;
            double h = box.maxX;
            double i = box.maxY;
            double j = box.maxZ;
            if (direction.getOffsetX() < 0) {
                d -= direction.getOffsetX() * f;
            } else {
                h -= direction.getOffsetX() * f;
            }

            if (direction.getOffsetY() < 0) {
                e -= direction.getOffsetY() * f;
            } else {
                i -= direction.getOffsetY() * f;
            }

            if (direction.getOffsetZ() < 0) {
                g -= direction.getOffsetZ() * f;
            } else {
                j -= direction.getOffsetZ() * f;
            }

            return new Box(d, e, g, h, i, j);
        } else {
            return null;
        }
    }

    private MovingBlockEntity getMovingBlockEntity(WorldView worldView, BlockPos blockPos) {
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
        return blockEntity instanceof MovingBlockEntity ? (MovingBlockEntity)blockEntity : null;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return null;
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
}

