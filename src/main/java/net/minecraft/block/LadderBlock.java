package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;

    protected LadderBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        this.updateShape(world, blockPos);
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
        BlockState blockState = worldView.getBlockState(blockPos);
        if (blockState.getBlock() == this) {
            float f = 0.1875F;
            switch ((Direction)blockState.get(FACING)) {
                case NORTH:
                    this.setShape(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
                    break;
                case SOUTH:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
                    break;
                case WEST:
                    this.setShape(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case EAST:
                default:
                    this.setShape(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos.west()).getBlock().isSolid()) {
            return true;
        } else if (world.getBlockState(blockPos.east()).getBlock().isSolid()) {
            return true;
        } else {
            return world.getBlockState(blockPos.north()).getBlock().isSolid() ? true : world.getBlockState(blockPos.south()).getBlock().isSolid();
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        if (direction.getAxis().isHorizontal() && this.canSurvive(world, blockPos, direction)) {
            return this.defaultState().set(FACING, direction);
        }

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (this.canSurvive(world, blockPos, direction2)) {
                return this.defaultState().set(FACING, direction2);
            }
        }

        return this.defaultState();
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        Direction direction = blockState.get(FACING);
        if (!this.canSurvive(world, blockPos, direction)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }

        super.neighborChanged(world, blockPos, blockState, block);
    }

    protected boolean canSurvive(World world, BlockPos blockPos, Direction direction) {
        return world.getBlockState(blockPos.offset(direction.getOpposite())).getBlock().isSolid();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction = Direction.byId(i);
        if (direction.getAxis() == Direction.Axis.Y) {
            direction = Direction.NORTH;
        }

        return this.defaultState().set(FACING, direction);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId();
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

