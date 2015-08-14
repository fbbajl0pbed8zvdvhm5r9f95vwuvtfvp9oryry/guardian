package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

    protected BannerBlock() {
        super(Material.WOOD);
        float f = 0.25F;
        float g = 1.0F;
        this.setShape(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, g, 0.5F + f);
    }

    @Override
    public String getName() {
        return I18n.translate("item.banner.white.name");
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World world, BlockPos blockPos) {
        this.updateShape(world, blockPos);
        return super.getOutlineShape(world, blockPos);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean isSolidRender() {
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

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.BANNER;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.BANNER);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BannerBlockEntity) {
            ItemStack itemStack = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)blockEntity).getBase());
            NbtCompound nbtCompound = new NbtCompound();
            blockEntity.writeNbt(nbtCompound);
            nbtCompound.remove("x");
            nbtCompound.remove("y");
            nbtCompound.remove("z");
            nbtCompound.remove("id");
            itemStack.addToNbt("BlockEntityTag", nbtCompound);
            dropItem(world, blockPos, itemStack);
        } else {
            super.dropItems(world, blockPos, blockState, f, i);
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return !this.isNeighboringCactus(world, blockPos) && super.canBePlaced(world, blockPos);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (blockEntity instanceof BannerBlockEntity) {
            BannerBlockEntity bannerBlockEntity = (BannerBlockEntity)blockEntity;
            ItemStack itemStack2 = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)blockEntity).getBase());
            NbtCompound nbtCompound = new NbtCompound();
            BannerBlockEntity.writeNbt(nbtCompound, bannerBlockEntity.getBase(), bannerBlockEntity.getPatternsNbt());
            itemStack2.addToNbt("BlockEntityTag", nbtCompound);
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
        public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
            return blockState.getBlock() != this ? blockState : blockState.set(ROTATION, rotation.apply(blockState.get(ROTATION), 16));
        }

        @Override
        public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
            return blockState.getBlock() != this ? blockState : blockState.set(ROTATION, mirror.apply(blockState.get(ROTATION), 16));
        }

        @Override
        public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
            if (!world.getBlockState(blockPos.down()).getBlock().getMaterial().isSolid()) {
                this.dropItems(world, blockPos, blockState, 0);
                world.removeBlock(blockPos);
            }

            super.neighborChanged(world, blockPos, blockState, block);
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
        public Wall() {
            this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        }

        @Override
        public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
            return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
        }

        @Override
        public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
            return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING)));
        }

        @Override
        public void updateShape(WorldView worldView, BlockPos blockPos) {
            Direction direction = worldView.getBlockState(blockPos).get(FACING);
            float f = 0.0F;
            float g = 0.78125F;
            float h = 0.0F;
            float i = 1.0F;
            float j = 0.125F;
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            switch (direction) {
                case NORTH:
                default:
                    this.setShape(h, f, 1.0F - j, i, g, 1.0F);
                    break;
                case SOUTH:
                    this.setShape(h, f, 0.0F, i, g, j);
                    break;
                case WEST:
                    this.setShape(1.0F - j, f, h, 1.0F, g, i);
                    break;
                case EAST:
                    this.setShape(0.0F, f, h, j, g, i);
            }
        }

        @Override
        public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
            Direction direction = blockState.get(FACING);
            if (!world.getBlockState(blockPos.offset(direction.getOpposite())).getBlock().getMaterial().isSolid()) {
                this.dropItems(world, blockPos, blockState, 0);
                world.removeBlock(blockPos);
            }

            super.neighborChanged(world, blockPos, blockState, block);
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

