package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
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
    public static final DefaultedRegistry<Item, DispenseBehavior> BEHAVIORS = new DefaultedRegistry<>(new DispenseItemBehavior());
    protected Random random = new Random();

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
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        this.updateFacing(world, blockPos, blockState);
    }

    private void updateFacing(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            Direction direction = blockState.get(FACING);
            boolean bl = world.getBlockState(blockPos.north()).isOpaque();
            boolean bl2 = world.getBlockState(blockPos.south()).isOpaque();
            if (direction == Direction.NORTH && bl && !bl2) {
                direction = Direction.SOUTH;
            } else if (direction == Direction.SOUTH && bl2 && !bl) {
                direction = Direction.NORTH;
            } else {
                boolean bl3 = world.getBlockState(blockPos.west()).isOpaque();
                boolean bl4 = world.getBlockState(blockPos.east()).isOpaque();
                if (direction == Direction.WEST && bl3 && !bl4) {
                    direction = Direction.EAST;
                } else if (direction == Direction.EAST && bl4 && !bl3) {
                    direction = Direction.WEST;
                }
            }

            world.setBlockState(blockPos, blockState.set(FACING, direction).set(TRIGGERED, false), 2);
        }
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
                    ItemStack itemStack2 = dispenseBehavior.dispense(blockSource, itemStack);
                    dispenserBlockEntity.setItem(i, itemStack2.size <= 0 ? null : itemStack2);
                }
            }
        }
    }

    protected DispenseBehavior getDispenseBehavior(ItemStack itemStack) {
        return BEHAVIORS.get(itemStack == null ? null : itemStack.getItem());
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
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
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            this.dispense(world, blockPos);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new DispenserBlockEntity();
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, PistonBaseBlock.getFacingForPlacement(world, blockPos, livingEntity)).set(TRIGGERED, false);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos, blockState.set(FACING, PistonBaseBlock.getFacingForPlacement(world, blockPos, livingEntity)), 2);
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof DispenserBlockEntity) {
            InventoryUtils.dropItems(world, blockPos, (DispenserBlockEntity)blockEntity);
            world.updateNeighborComparators(blockPos, this);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    public static IPosition getDispensePos(IBlockSource iBlockSource) {
        Direction direction = getDirection(iBlockSource.getBlockMetadata());
        double d = iBlockSource.getX() + 0.7 * direction.getOffsetX();
        double e = iBlockSource.getY() + 0.7 * direction.getOffsetY();
        double f = iBlockSource.getZ() + 0.7 * direction.getOffsetZ();
        return new Position(d, e, f);
    }

    public static Direction getDirection(int i) {
        return Direction.byId(i & 7);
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateForRendering(BlockState blockState) {
        return this.defaultState().set(FACING, Direction.SOUTH);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, getDirection(i)).set(TRIGGERED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(TRIGGERED)) {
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
        return new StateDefinition(this, FACING, TRIGGERED);
    }
}

