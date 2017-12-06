package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.Position;
import net.minecraft.util.registry.DefaultedRegistry;
import net.minecraft.world.BlockSource;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class DispenserBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = FacingBlock.FACING;
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");
    private static final DefaultedRegistry<Item, DispenseBehavior> BEHAVIORS = new DefaultedRegistry<>(new DispenseItemBehavior());
    protected Random random = new Random();

    public static void registerDispenseBehavior(ItemLike itemLike, DispenseBehavior dispenseBehavior) {
        BEHAVIORS.put(itemLike.asItem(), dispenseBehavior);
    }

    protected DispenserBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TRIGGERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getTickRate(World world) {
        return 4;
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
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof DispenserBlockEntity) {
            playerEntity.openChestMenu((DispenserBlockEntity)blockEntity);
            if (blockEntity instanceof DropperBlockEntity) {
                playerEntity.incrementStat(Stats.DROPPERS_INSPECTED);
            } else {
                playerEntity.incrementStat(Stats.DISPENSERS_INSPECTED);
            }
        }

        return true;
    }

    protected void dispense(World world, BlockPos blockPos) {
        BlockSource blockSource = new BlockSource(world, blockPos);
        DispenserBlockEntity dispenserBlockEntity = blockSource.getBlockEntity();
        if (dispenserBlockEntity != null) {
            int i = dispenserBlockEntity.pickNonEmptySlot();
            if (i < 0) {
                world.doEvent(1001, blockPos, 0);
            } else {
                ItemStack itemStack = dispenserBlockEntity.getItem(i);
                DispenseBehavior dispenseBehavior = this.getDispenseBehavior(itemStack);
                if (dispenseBehavior != DispenseBehavior.NONE) {
                    dispenserBlockEntity.setItem(i, dispenseBehavior.dispense(blockSource, itemStack));
                }
            }
        }
    }

    protected DispenseBehavior getDispenseBehavior(ItemStack itemStack) {
        return BEHAVIORS.get(itemStack.getItem());
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        boolean bl = world.hasNeighborSignal(blockPos) || world.hasNeighborSignal(blockPos.up());
        boolean bl2 = blockState.get(TRIGGERED);
        if (bl && !bl2) {
            world.scheduleTick(blockPos, this, this.getTickRate(world));
            world.setBlockState(blockPos, blockState.set(TRIGGERED, true), 4);
        } else if (!bl && bl2) {
            world.setBlockState(blockPos, blockState.set(TRIGGERED, false), 4);
        }
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            this.dispense(world, blockPos);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new DispenserBlockEntity();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getNearestLookingDirection().getOpposite());
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                InventoryUtils.dropItems(world, blockPos, (DispenserBlockEntity)blockEntity);
                world.updateNeighborComparators(blockPos, this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
        }
    }

    public static IPosition getDispensePos(IBlockSource iBlockSource) {
        Direction direction = iBlockSource.getBlockState().get(FACING);
        double d = iBlockSource.getX() + 0.7 * direction.getOffsetX();
        double e = iBlockSource.getY() + 0.7 * direction.getOffsetY();
        double f = iBlockSource.getZ() + 0.7 * direction.getOffsetZ();
        return new Position(d, e, f);
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(world.getBlockEntity(blockPos));
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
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
        return new StateDefinition(this, FACING, TRIGGERED);
    }
}

