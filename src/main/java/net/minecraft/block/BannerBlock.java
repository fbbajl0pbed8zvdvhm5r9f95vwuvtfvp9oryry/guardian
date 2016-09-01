package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BannerBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);
    protected static final Box SHAPE = new Box(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);

    protected BannerBlock() {
        super(Material.WOOD);
    }

    @Override
    public String getName() {
        return I18n.translate("item.banner.white.name");
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new BannerBlockEntity();
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.BANNER;
    }

    private ItemStack getAsItem(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BannerBlockEntity) {
            ItemStack itemStack = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)blockEntity).getBase());
            NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
            nbtCompound.remove("x");
            nbtCompound.remove("y");
            nbtCompound.remove("z");
            nbtCompound.remove("id");
            itemStack.addToNbt("BlockEntityTag", nbtCompound);
            return itemStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        ItemStack itemStack = this.getAsItem(world, blockPos, blockState);
        return itemStack.isEmpty() ? new ItemStack(Items.BANNER) : itemStack;
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        ItemStack itemStack = this.getAsItem(world, blockPos, blockState);
        if (itemStack.isEmpty()) {
            super.dropItems(world, blockPos, blockState, f, i);
        } else {
            dropItem(world, blockPos, itemStack);
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return !this.isNeighboringCactus(world, blockPos) && super.canBePlaced(world, blockPos);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (blockEntity instanceof BannerBlockEntity) {
            BannerBlockEntity bannerBlockEntity = (BannerBlockEntity)blockEntity;
            ItemStack itemStack2 = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)blockEntity).getBase());
            NbtCompound nbtCompound = new NbtCompound();
            BannerBlockEntity.writeNbt(nbtCompound, bannerBlockEntity.getBase(), bannerBlockEntity.getPatternsNbt());
            itemStack2.addToNbt("BlockEntityTag", nbtCompound);
            if (((BannerBlockEntity)blockEntity).hasCustomName()) {
                itemStack2.setHoverName(((BannerBlockEntity)blockEntity).getName());
            }

            dropItem(world, blockPos, itemStack2);
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, null, itemStack);
        }
    }

    public static class Standing extends BannerBlock {
        public Standing() {
            this.setDefaultState(this.stateDefinition.any().set(ROTATION, 0));
        }

        @Override
        public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
            return SHAPE;
        }

        @Override
        public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
            return blockState.set(ROTATION, blockRotation.apply(blockState.get(ROTATION), 16));
        }

        @Override
        public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
            return blockState.set(ROTATION, blockMirror.apply(blockState.get(ROTATION), 16));
        }

        @Override
        public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block) {
            if (!world.getBlockState(blockPos.down()).getMaterial().isSolid()) {
                this.dropItems(world, blockPos, blockState, 0);
                world.removeBlock(blockPos);
            }

            super.neighborChanged(blockState, world, blockPos, block);
        }

        @Override
        public BlockState getStateFromMetadata(int i) {
            return this.defaultState().set(ROTATION, i);
        }

        @Override
        public int getMetadataFromState(BlockState blockState) {
            return blockState.get(ROTATION);
        }

        @Override
        protected StateDefinition createStateDefinition() {
            return new StateDefinition(this, ROTATION);
        }
    }

    public static class Wall extends BannerBlock {
        protected static final Box SHAPE_NORTH = new Box(0.0, 0.0, 0.875, 1.0, 0.78125, 1.0);
        protected static final Box SHAPE_SOUTH = new Box(0.0, 0.0, 0.0, 1.0, 0.78125, 0.125);
        protected static final Box SHAPE_WEST = new Box(0.875, 0.0, 0.0, 1.0, 0.78125, 1.0);
        protected static final Box SHAPE_EAST = new Box(0.0, 0.0, 0.0, 0.125, 0.78125, 1.0);

        public Wall() {
            this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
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
        public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
            switch ((Direction)blockState.get(FACING)) {
                case NORTH:
                default:
                    return SHAPE_NORTH;
                case SOUTH:
                    return SHAPE_SOUTH;
                case WEST:
                    return SHAPE_WEST;
                case EAST:
                    return SHAPE_EAST;
            }
        }

        @Override
        public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block) {
            Direction direction = blockState.get(FACING);
            if (!world.getBlockState(blockPos.offset(direction.getOpposite())).getMaterial().isSolid()) {
                this.dropItems(world, blockPos, blockState, 0);
                world.removeBlock(blockPos);
            }

            super.neighborChanged(blockState, world, blockPos, block);
        }

        @Override
        public BlockState getStateFromMetadata(int i) {
            Direction direction = Direction.byId(i);
            if (direction.getAxis() == Direction.Axis.Y) {
                direction = Direction.NORTH;
            }

            return this.defaultState().set(FACING, direction);
        }

        @Override
        public int getMetadataFromState(BlockState blockState) {
            return blockState.get(FACING).getId();
        }

        @Override
        protected StateDefinition createStateDefinition() {
            return new StateDefinition(this, FACING);
        }
    }
}

