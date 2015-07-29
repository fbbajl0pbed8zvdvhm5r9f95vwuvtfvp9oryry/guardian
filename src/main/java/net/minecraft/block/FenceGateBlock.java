package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceGateBlock extends HorizontalFacingBlock {
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty IN_WALL = BooleanProperty.of("in_wall");

    public FenceGateBlock(PlanksBlock.Variant variant) {
        super(Material.WOOD, variant.getColor());
        this.setDefaultState(this.stateDefinition.any().set(OPEN, false).set(POWERED, false).set(IN_WALL, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction.Axis axis = blockState.get(FACING).getAxis();
        if (axis == Direction.Axis.Z
                && (
                    worldView.getBlockState(blockPos.west()).getBlock() == Blocks.COBBLESTONE_WALL
                        || worldView.getBlockState(blockPos.east()).getBlock() == Blocks.COBBLESTONE_WALL
                )
            || axis == Direction.Axis.X
                && (
                    worldView.getBlockState(blockPos.north()).getBlock() == Blocks.COBBLESTONE_WALL
                        || worldView.getBlockState(blockPos.south()).getBlock() == Blocks.COBBLESTONE_WALL
                )) {
            blockState = blockState.set(IN_WALL, true);
        }

        return blockState;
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
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).getBlock().getMaterial().isSolid() ? super.canBePlaced(world, blockPos) : false;
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(OPEN)) {
            return null;
        }

        Direction.Axis axis = blockState.get(FACING).getAxis();
        return axis == Direction.Axis.Z
            ? new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ() + 0.375F, blockPos.getX() + 1, blockPos.getY() + 1.5F, blockPos.getZ() + 0.625F)
            : new Box(blockPos.getX() + 0.375F, blockPos.getY(), blockPos.getZ(), blockPos.getX() + 0.625F, blockPos.getY() + 1.5F, blockPos.getZ() + 1);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        Direction.Axis axis = worldView.getBlockState(blockPos).get(FACING).getAxis();
        if (axis == Direction.Axis.Z) {
            this.setShape(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
        } else {
            this.setShape(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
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
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos).get(OPEN);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing()).set(OPEN, false).set(POWERED, false).set(IN_WALL, false);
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
        if (blockState.get(OPEN)) {
            blockState = blockState.set(OPEN, false);
            world.setBlockState(blockPos, blockState, 2);
        } else {
            Direction direction2 = Direction.byRotation(playerEntity.yaw);
            if (blockState.get(FACING) == direction2.getOpposite()) {
                blockState = blockState.set(FACING, direction2);
            }

            blockState = blockState.set(OPEN, true);
            world.setBlockState(blockPos, blockState, 2);
        }

        world.doEvent(playerEntity, blockState.get(OPEN) ? 1003 : 1006, blockPos, 0);
        return true;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            if (bl || block.isSignalSource()) {
                if (bl && !blockState.get(OPEN) && !blockState.get(POWERED)) {
                    world.setBlockState(blockPos, blockState.set(OPEN, true).set(POWERED, true), 2);
                    world.doEvent(null, 1003, blockPos, 0);
                } else if (!bl && blockState.get(OPEN) && blockState.get(POWERED)) {
                    world.setBlockState(blockPos, blockState.set(OPEN, false).set(POWERED, false), 2);
                    world.doEvent(null, 1006, blockPos, 0);
                } else if (bl != blockState.get(POWERED)) {
                    world.setBlockState(blockPos, blockState.set(POWERED, bl), 2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i)).set(OPEN, (i & 4) != 0).set(POWERED, (i & 8) != 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        if (blockState.get(OPEN)) {
            i |= 4;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, POWERED, IN_WALL);
    }
}

