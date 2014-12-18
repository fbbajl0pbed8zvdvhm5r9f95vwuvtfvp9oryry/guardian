package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPointerImpl;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.PositionImpl;
import net.minecraft.util.registry.DefaultedRegistry;
import net.minecraft.world.World;

public class DispenserBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");
    public static final DefaultedRegistry SPECIAL_ITEMS = new DefaultedRegistry(new ItemDispenserBehavior());
    protected Random random = new Random();

    protected DispenserBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(TRIGGERED, false));
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public int getTickRate(World var1) {
        return 4;
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        super.onCreation(var1, var2, var3);
        this.setDirection(var1, var2, var3);
    }

    private void setDirection(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            Direction var4 = (Direction)var3.get(FACING);
            boolean var5 = var1.getBlockState(var2.north()).getBlock().isFullBlock();
            boolean var6 = var1.getBlockState(var2.south()).getBlock().isFullBlock();
            if (var4 == Direction.NORTH && var5 && !var6) {
                var4 = Direction.SOUTH;
            } else if (var4 == Direction.SOUTH && var6 && !var5) {
                var4 = Direction.NORTH;
            } else {
                boolean var7 = var1.getBlockState(var2.west()).getBlock().isFullBlock();
                boolean var8 = var1.getBlockState(var2.east()).getBlock().isFullBlock();
                if (var4 == Direction.WEST && var7 && !var8) {
                    var4 = Direction.EAST;
                } else if (var4 == Direction.EAST && var8 && !var7) {
                    var4 = Direction.WEST;
                }
            }

            var1.setBlockState(var2, var3.with(FACING, var4).with(TRIGGERED, false), 2);
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof DispenserBlockEntity) {
            var4.openInventory((DispenserBlockEntity)var9);
            if (var9 instanceof DropperBlockEntity) {
                var4.incrementStat(Stats.INTERACTIONS_WITH_DROPPER);
            } else {
                var4.incrementStat(Stats.INTERACTIONS_WITH_DISPENSER);
            }
        }

        return true;
    }

    protected void dispense(World var1, BlockPos var2) {
        BlockPointerImpl var3 = new BlockPointerImpl(var1, var2);
        DispenserBlockEntity var4 = (DispenserBlockEntity)var3.getBlockEntity();
        if (var4 != null) {
            int var5 = var4.chooseNonEmptySlot();
            if (var5 < 0) {
                var1.syncGlobalEvent(1001, var2, 0);
            } else {
                ItemStack var6 = var4.getInvStack(var5);
                DispenserBehavior var7 = this.getBehaviorForItem(var6);
                if (var7 != DispenserBehavior.INSTANCE) {
                    ItemStack var8 = var7.dispense(var3, var6);
                    var4.setInvStack(var5, var8.count == 0 ? null : var8);
                }
            }
        }
    }

    protected DispenserBehavior getBehaviorForItem(ItemStack var1) {
        return (DispenserBehavior)SPECIAL_ITEMS.get(var1 == null ? null : var1.getItem());
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = var1.isReceivingRedstonePower(var2) || var1.isReceivingRedstonePower(var2.up());
        boolean var6 = (Boolean)var3.get(TRIGGERED);
        if (var5 && !var6) {
            var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
            var1.setBlockState(var2, var3.with(TRIGGERED, true), 4);
        } else if (!var5 && var6) {
            var1.setBlockState(var2, var3.with(TRIGGERED, false), 4);
        }
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            this.dispense(var1, var2);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DispenserBlockEntity();
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, PistonBlock.getDirectionFromEntity(var1, var2, var8)).with(TRIGGERED, false);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.with(FACING, PistonBlock.getDirectionFromEntity(var1, var2, var4)), 2);
        if (var5.hasCustomName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)var6).setCustomName(var5.getCustomName());
            }
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof DispenserBlockEntity) {
            ItemScatterer.spawn(var1, var2, (DispenserBlockEntity)var4);
            var1.updateHorizontalAdjacent(var2, this);
        }

        super.onBreaking(var1, var2, var3);
    }

    public static Position getPosition(BlockPointer var0) {
        Direction var1 = getDirection(var0.getBlockStateData());
        double var2 = var0.getX() + 0.7 * var1.getOffsetX();
        double var4 = var0.getY() + 0.7 * var1.getOffsetY();
        double var6 = var0.getZ() + 0.7 * var1.getOffsetZ();
        return new PositionImpl(var2, var4, var6);
    }

    public static Direction getDirection(int var0) {
        return Direction.getById(var0 & 7);
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        return ScreenHandler.calculateComparatorOutput(var1.getBlockEntity(var2));
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getRenderState(BlockState var1) {
        return this.getDefaultState().with(FACING, Direction.SOUTH);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, getDirection(var1)).with(TRIGGERED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(TRIGGERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, TRIGGERED);
    }
}

