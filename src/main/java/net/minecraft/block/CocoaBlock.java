package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 2);

    public CocoaBlock() {
        super(Material.PLANT);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(AGE, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!this.isSupported(world, blockPos, blockState)) {
            this.breakCocao(world, blockPos, blockState);
        } else if (world.random.nextInt(5) == 0) {
            int i = blockState.get(AGE);
            if (i < 2) {
                world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
            }
        }
    }

    public boolean isSupported(World world, BlockPos blockPos, BlockState blockState) {
        blockPos = blockPos.offset(blockState.get(FACING));
        BlockState blockState2 = world.getBlockState(blockPos);
        return blockState2.getBlock() == Blocks.LOG && blockState2.get(LogBlock.VARIANT) == PlanksBlock.Variant.JUNGLE;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        this.updateShape(blockState);
        return super.getCollisionShape(world, blockPos, blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World world, BlockPos blockPos) {
        this.updateShape(world, blockPos);
        return super.getOutlineShape(world, blockPos);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.updateShape(worldView.getBlockState(blockPos));
    }

    private void updateShape(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        int i = blockState.get(AGE);
        int j = 4 + i * 2;
        int k = 5 + i * 2;
        float f = j / 2.0F;
        switch (direction) {
            case SOUTH:
                this.setShape((8.0F - f) / 16.0F, (12.0F - k) / 16.0F, (15.0F - j) / 16.0F, (8.0F + f) / 16.0F, 0.75F, 0.9375F);
                break;
            case NORTH:
                this.setShape((8.0F - f) / 16.0F, (12.0F - k) / 16.0F, 0.0625F, (8.0F + f) / 16.0F, 0.75F, (1.0F + j) / 16.0F);
                break;
            case WEST:
                this.setShape(0.0625F, (12.0F - k) / 16.0F, (8.0F - f) / 16.0F, (1.0F + j) / 16.0F, 0.75F, (8.0F + f) / 16.0F);
                break;
            case EAST:
                this.setShape((15.0F - j) / 16.0F, (12.0F - k) / 16.0F, (8.0F - f) / 16.0F, 0.9375F, 0.75F, (8.0F + f) / 16.0F);
        }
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
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        Direction direction = Direction.byRotation(livingEntity.yaw);
        world.setBlockState(blockPos, blockState.set(FACING, direction), 2);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        if (!direction.getAxis().isHorizontal()) {
            direction = Direction.NORTH;
        }

        return this.defaultState().set(FACING, direction.getOpposite()).set(AGE, 0);
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!this.isSupported(world, blockPos, blockState)) {
            this.breakCocao(world, blockPos, blockState);
        }
    }

    private void breakCocao(World world, BlockPos blockPos, BlockState blockState) {
        world.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
        this.dropItems(world, blockPos, blockState, 0);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        int j = blockState.get(AGE);
        int k = 1;
        if (j >= 2) {
            k = 3;
        }

        for (int l = 0; l < k; l++) {
            dropItem(world, blockPos, new ItemStack(Items.DYE, 1, DyeColor.BROWN.getMetadata()));
        }
    }

    @Override
    public int getPickItemMetadata(World world, BlockPos blockPos) {
        return DyeColor.BROWN.getMetadata();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return Items.DYE;
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) < 2;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        world.setBlockState(blockPos, blockState.set(AGE, blockState.get(AGE) + 1), 2);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i)).set(AGE, (i & 15) >> 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        return i | blockState.get(AGE) << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, AGE);
    }
}

