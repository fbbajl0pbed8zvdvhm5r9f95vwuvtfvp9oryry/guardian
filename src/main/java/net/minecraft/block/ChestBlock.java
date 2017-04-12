package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ChestBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    protected static final Box NORTH_SHAPE = new Box(0.0625, 0.0, 0.0, 0.9375, 0.875, 0.9375);
    protected static final Box SOUTH_SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 0.875, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.0, 0.0, 0.0625, 0.9375, 0.875, 0.9375);
    protected static final Box EAST_SHAPE = new Box(0.0625, 0.0, 0.0625, 1.0, 0.875, 0.9375);
    protected static final Box SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375);
    public final ChestBlock.Type type;

    protected ChestBlock(ChestBlock.Type type) {
        super(Material.WOOD);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.type = type;
        this.setCreativeModeTab(type == ChestBlock.Type.TRAP ? CreativeModeTab.REDSTONE : CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (worldView.getBlockState(blockPos.north()).getBlock() == this) {
            return NORTH_SHAPE;
        } else if (worldView.getBlockState(blockPos.south()).getBlock() == this) {
            return SOUTH_SHAPE;
        } else if (worldView.getBlockState(blockPos.west()).getBlock() == this) {
            return WEST_SHAPE;
        } else {
            return worldView.getBlockState(blockPos.east()).getBlock() == this ? EAST_SHAPE : SHAPE;
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.updateState(world, blockPos, blockState);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (blockState2.getBlock() == this) {
                this.updateState(world, blockPos2, blockState2);
            }
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing());
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        Direction direction = Direction.byIdHorizontal(MathHelper.floor(livingEntity.yaw * 4.0F / 360.0F + 0.5) & 3).getOpposite();
        blockState = blockState.set(FACING, direction);
        BlockPos blockPos2 = blockPos.north();
        BlockPos blockPos3 = blockPos.south();
        BlockPos blockPos4 = blockPos.west();
        BlockPos blockPos5 = blockPos.east();
        boolean bl = this == world.getBlockState(blockPos2).getBlock();
        boolean bl2 = this == world.getBlockState(blockPos3).getBlock();
        boolean bl3 = this == world.getBlockState(blockPos4).getBlock();
        boolean bl4 = this == world.getBlockState(blockPos5).getBlock();
        if (!bl && !bl2 && !bl3 && !bl4) {
            world.setBlockState(blockPos, blockState, 3);
        } else if (direction.getAxis() != Direction.Axis.X || !bl && !bl2) {
            if (direction.getAxis() == Direction.Axis.Z && (bl3 || bl4)) {
                if (bl3) {
                    world.setBlockState(blockPos4, blockState, 3);
                } else {
                    world.setBlockState(blockPos5, blockState, 3);
                }

                world.setBlockState(blockPos, blockState, 3);
            }
        } else {
            if (bl) {
                world.setBlockState(blockPos2, blockState, 3);
            } else {
                world.setBlockState(blockPos3, blockState, 3);
            }

            world.setBlockState(blockPos, blockState, 3);
        }

        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                ((ChestBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    public BlockState updateState(World world, BlockPos blockPos, BlockState blockState) {
        if (world.isClient) {
            return blockState;
        }

        BlockState blockState2 = world.getBlockState(blockPos.north());
        BlockState blockState3 = world.getBlockState(blockPos.south());
        BlockState blockState4 = world.getBlockState(blockPos.west());
        BlockState blockState5 = world.getBlockState(blockPos.east());
        Direction direction = blockState.get(FACING);
        if (blockState2.getBlock() != this && blockState3.getBlock() != this) {
            boolean bl = blockState2.isOpaque();
            boolean bl2 = blockState3.isOpaque();
            if (blockState4.getBlock() == this || blockState5.getBlock() == this) {
                BlockPos blockPos3 = blockState4.getBlock() == this ? blockPos.west() : blockPos.east();
                BlockState blockState8 = world.getBlockState(blockPos3.north());
                BlockState blockState9 = world.getBlockState(blockPos3.south());
                direction = Direction.SOUTH;
                Direction direction4;
                if (blockState4.getBlock() == this) {
                    direction4 = blockState4.get(FACING);
                } else {
                    direction4 = blockState5.get(FACING);
                }

                if (direction4 == Direction.NORTH) {
                    direction = Direction.NORTH;
                }

                if ((bl || blockState8.isOpaque()) && !bl2 && !blockState9.isOpaque()) {
                    direction = Direction.SOUTH;
                }

                if ((bl2 || blockState9.isOpaque()) && !bl && !blockState8.isOpaque()) {
                    direction = Direction.NORTH;
                }
            }
        } else {
            BlockPos blockPos2 = blockState2.getBlock() == this ? blockPos.north() : blockPos.south();
            BlockState blockState6 = world.getBlockState(blockPos2.west());
            BlockState blockState7 = world.getBlockState(blockPos2.east());
            direction = Direction.EAST;
            Direction direction2;
            if (blockState2.getBlock() == this) {
                direction2 = blockState2.get(FACING);
            } else {
                direction2 = blockState3.get(FACING);
            }

            if (direction2 == Direction.WEST) {
                direction = Direction.WEST;
            }

            if ((blockState4.isOpaque() || blockState6.isOpaque()) && !blockState5.isOpaque() && !blockState7.isOpaque()) {
                direction = Direction.EAST;
            }

            if ((blockState5.isOpaque() || blockState7.isOpaque()) && !blockState4.isOpaque() && !blockState6.isOpaque()) {
                direction = Direction.WEST;
            }
        }

        blockState = blockState.set(FACING, direction);
        world.setBlockState(blockPos, blockState, 3);
        return blockState;
    }

    public BlockState updateFacing(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = null;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            BlockState blockState2 = world.getBlockState(blockPos.offset(direction2));
            if (blockState2.getBlock() == this) {
                return blockState;
            }

            if (blockState2.isOpaque()) {
                if (direction != null) {
                    direction = null;
                    break;
                }

                direction = direction2;
            }
        }

        if (direction != null) {
            return blockState.set(FACING, direction.getOpposite());
        }

        Direction direction3 = blockState.get(FACING);
        if (world.getBlockState(blockPos.offset(direction3)).isOpaque()) {
            direction3 = direction3.getOpposite();
        }

        if (world.getBlockState(blockPos.offset(direction3)).isOpaque()) {
            direction3 = direction3.clockwiseY();
        }

        if (world.getBlockState(blockPos.offset(direction3)).isOpaque()) {
            direction3 = direction3.getOpposite();
        }

        return blockState.set(FACING, direction3);
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        int i = 0;
        BlockPos blockPos2 = blockPos.west();
        BlockPos blockPos3 = blockPos.east();
        BlockPos blockPos4 = blockPos.north();
        BlockPos blockPos5 = blockPos.south();
        if (world.getBlockState(blockPos2).getBlock() == this) {
            if (this.isDoubleChest(world, blockPos2)) {
                return false;
            }

            i++;
        }

        if (world.getBlockState(blockPos3).getBlock() == this) {
            if (this.isDoubleChest(world, blockPos3)) {
                return false;
            }

            i++;
        }

        if (world.getBlockState(blockPos4).getBlock() == this) {
            if (this.isDoubleChest(world, blockPos4)) {
                return false;
            }

            i++;
        }

        if (world.getBlockState(blockPos5).getBlock() == this) {
            if (this.isDoubleChest(world, blockPos5)) {
                return false;
            }

            i++;
        }

        return i <= 1;
    }

    private boolean isDoubleChest(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock() != this) {
            return false;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (world.getBlockState(blockPos.offset(direction)).getBlock() == this) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof ChestBlockEntity) {
            blockEntity.clearBlockCache();
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof Inventory) {
            InventoryUtils.dropItems(world, blockPos, (Inventory)blockEntity);
            world.updateNeighborComparators(blockPos, this);
        }

        super.onRemoved(world, blockPos, blockState);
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

        LockableMenuProvider lockableMenuProvider = this.getMenuProvider(world, blockPos);
        if (lockableMenuProvider != null) {
            playerEntity.openChestMenu(lockableMenuProvider);
            if (this.type == ChestBlock.Type.BASIC) {
                playerEntity.incrementStat(Stats.CHESTS_OPENED);
            } else if (this.type == ChestBlock.Type.TRAP) {
                playerEntity.incrementStat(Stats.TRAPPED_CHESTS_TRIGGERED);
            }
        }

        return true;
    }

    @Nullable
    public LockableMenuProvider getMenuProvider(World world, BlockPos blockPos) {
        return this.getCombinedMenuProvider(world, blockPos, false);
    }

    @Nullable
    public LockableMenuProvider getCombinedMenuProvider(World world, BlockPos blockPos, boolean bl) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (!(blockEntity instanceof ChestBlockEntity)) {
            return null;
        }

        LockableMenuProvider lockableMenuProvider = (ChestBlockEntity)blockEntity;
        if (!bl && this.isLocked(world, blockPos)) {
            return null;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block == this) {
                if (this.isLocked(world, blockPos2)) {
                    return null;
                }

                BlockEntity blockEntity2 = world.getBlockEntity(blockPos2);
                if (blockEntity2 instanceof ChestBlockEntity) {
                    if (direction != Direction.WEST && direction != Direction.NORTH) {
                        lockableMenuProvider = new DoubleInventory("container.chestDouble", lockableMenuProvider, (ChestBlockEntity)blockEntity2);
                    } else {
                        lockableMenuProvider = new DoubleInventory("container.chestDouble", (ChestBlockEntity)blockEntity2, lockableMenuProvider);
                    }
                }
            }
        }

        return lockableMenuProvider;
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new ChestBlockEntity();
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return this.type == ChestBlock.Type.TRAP;
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!blockState.isSignalSource()) {
            return 0;
        }

        int i = 0;
        BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
        if (blockEntity instanceof ChestBlockEntity) {
            i = ((ChestBlockEntity)blockEntity).viewerCount;
        }

        return MathHelper.clamp(i, 0, 15);
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP ? blockState.getSignal(worldView, blockPos, direction) : 0;
    }

    private boolean isLocked(World world, BlockPos blockPos) {
        return this.isLockedByBlock(world, blockPos) || this.isLockedByOcelot(world, blockPos);
    }

    private boolean isLockedByBlock(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.up()).isSolid();
    }

    private boolean isLockedByOcelot(World world, BlockPos blockPos) {
        for (Entity entity : world.getEntitiesOfType(
            OcelotEntity.class, new Box(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 2, blockPos.getZ() + 1)
        )) {
            OcelotEntity ocelotEntity = (OcelotEntity)entity;
            if (ocelotEntity.isSitting()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(this.getMenuProvider(world, blockPos));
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
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    public enum Type {
        BASIC,
        TRAP;
    }
}

