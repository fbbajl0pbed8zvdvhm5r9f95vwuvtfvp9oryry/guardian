package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class HopperBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new Predicate<Direction>() {
        public boolean apply(@Nullable Direction direction) {
            return direction != Direction.UP;
        }
    });
    public static final BooleanProperty ENABLED = BooleanProperty.of("enabled");
    protected static final Box DOWN_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.625, 1.0);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.125);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.875, 1.0, 1.0, 1.0);
    protected static final Box EAST_SHAPE = new Box(0.875, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.0, 0.0, 0.0, 0.125, 1.0, 1.0);

    public HopperBlock() {
        super(Material.IRON, MapColor.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.DOWN).set(ENABLED, true));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return FULL_BLOCK_SHAPE;
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        addCollision(blockPos, box, list, DOWN_SHAPE);
        addCollision(blockPos, box, list, WEST_SHAPE);
        addCollision(blockPos, box, list, EAST_SHAPE);
        addCollision(blockPos, box, list, NORTH_SHAPE);
        addCollision(blockPos, box, list, SOUTH_SHAPE);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        Direction direction2 = direction.getOpposite();
        if (direction2 == Direction.UP) {
            direction2 = Direction.DOWN;
        }

        return this.defaultState().set(FACING, direction2).set(ENABLED, true);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new HopperBlockEntity();
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        super.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof HopperBlockEntity) {
                ((HopperBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return true;
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.updateEnabled(world, blockPos, blockState);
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
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof HopperBlockEntity) {
            playerEntity.openChestMenu((HopperBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.HOPPERS_INSPECTED);
        }

        return true;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.updateEnabled(world, blockPos, blockState);
    }

    private void updateEnabled(World world, BlockPos blockPos, BlockState blockState) {
        boolean bl = !world.hasNeighborSignal(blockPos);
        if (bl != blockState.get(ENABLED)) {
            world.setBlockState(blockPos, blockState.set(ENABLED, bl), 4);
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof HopperBlockEntity) {
            InventoryUtils.dropItems(world, blockPos, (HopperBlockEntity)blockEntity);
            world.updateNeighborComparators(blockPos, this);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    public static Direction getFacing(int i) {
        return Direction.byId(i & 7);
    }

    public static boolean isEnabled(int i) {
        return (i & 8) != 8;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(world.getBlockEntity(blockPos));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, getFacing(i)).set(ENABLED, isEnabled(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (!blockState.get(ENABLED)) {
            i |= 8;
        }

        return i;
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, ENABLED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP ? FaceShape.BOWL : FaceShape.UNDEFINED;
    }
}

