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
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.Position;
import net.minecraft.util.registry.DefaultedRegistry;
import net.minecraft.world.BlockSource;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class DispenserBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");
    public static final DefaultedRegistry BEHAVIORS = new DefaultedRegistry(new DispenseItemBehavior());
    protected Random random = new Random();

    protected DispenserBlock() {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TRIGGERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getTickRate(World var1) {
        return 4;
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        super.onAdded(var1, var2, var3);
        this.updateFacing(var1, var2, var3);
    }

    private void updateFacing(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            Direction var4 = (Direction)var3.get(FACING);
            boolean var5 = var1.getBlockState(var2.north()).getBlock().isOpaque();
            boolean var6 = var1.getBlockState(var2.south()).getBlock().isOpaque();
            if (var4 == Direction.NORTH && var5 && !var6) {
                var4 = Direction.SOUTH;
            } else if (var4 == Direction.SOUTH && var6 && !var5) {
                var4 = Direction.NORTH;
            } else {
                boolean var7 = var1.getBlockState(var2.west()).getBlock().isOpaque();
                boolean var8 = var1.getBlockState(var2.east()).getBlock().isOpaque();
                if (var4 == Direction.WEST && var7 && !var8) {
                    var4 = Direction.EAST;
                } else if (var4 == Direction.EAST && var8 && !var7) {
                    var4 = Direction.WEST;
                }
            }

            var1.setBlockState(var2, var3.set(FACING, var4).set(TRIGGERED, false), 2);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof DispenserBlockEntity) {
            var4.openChestMenu((DispenserBlockEntity)var9);
            if (var9 instanceof DropperBlockEntity) {
                var4.incrementStat(Stats.DROPPERS_INSPECTED);
            } else {
                var4.incrementStat(Stats.DISPENSERS_INSPECTED);
            }
        }

        return true;
    }

    protected void dispense(World var1, BlockPos var2) {
        BlockSource var3 = new BlockSource(var1, var2);
        DispenserBlockEntity var4 = (DispenserBlockEntity)var3.getBlockEntity();
        if (var4 != null) {
            int var5 = var4.pickNonEmptySlot();
            if (var5 < 0) {
                var1.doEvent(1001, var2, 0);
            } else {
                ItemStack var6 = var4.getItem(var5);
                DispenseBehavior var7 = this.getDispenseBehavior(var6);
                if (var7 != DispenseBehavior.NONE) {
                    ItemStack var8 = var7.dispense(var3, var6);
                    var4.setItem(var5, var8.size == 0 ? null : var8);
                }
            }
        }
    }

    protected DispenseBehavior getDispenseBehavior(ItemStack var1) {
        return (DispenseBehavior)BEHAVIORS.get(var1 == null ? null : var1.getItem());
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = var1.hasNeighborSignal(var2) || var1.hasNeighborSignal(var2.up());
        boolean var6 = (Boolean)var3.get(TRIGGERED);
        if (var5 && !var6) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
            var1.setBlockState(var2, var3.set(TRIGGERED, true), 4);
        } else if (!var5 && var6) {
            var1.setBlockState(var2, var3.set(TRIGGERED, false), 4);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            this.dispense(var1, var2);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DispenserBlockEntity();
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, PistonBaseBlock.getFacingForPlacement(var1, var2, var8)).set(TRIGGERED, false);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.set(FACING, PistonBaseBlock.getFacingForPlacement(var1, var2, var4)), 2);
        if (var5.hasCustomHoverName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof DispenserBlockEntity) {
                ((DispenserBlockEntity)var6).setCustomName(var5.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof DispenserBlockEntity) {
            InventoryUtils.dropItems(var1, var2, (DispenserBlockEntity)var4);
            var1.updateNeighborComparators(var2, this);
        }

        super.onRemoved(var1, var2, var3);
    }

    public static IPosition getDispensePos(IBlockSource var0) {
        Direction var1 = getDirection(var0.getBlockMetadata());
        double var2 = var0.getX() + 0.7 * var1.getOffsetX();
        double var4 = var0.getY() + 0.7 * var1.getOffsetY();
        double var6 = var0.getZ() + 0.7 * var1.getOffsetZ();
        return new Position(var2, var4, var6);
    }

    public static Direction getDirection(int var0) {
        return Direction.byId(var0 & 7);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal(var1.getBlockEntity(var2));
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateForRendering(BlockState var1) {
        return this.defaultState().set(FACING, Direction.SOUTH);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, getDirection(var1)).set(TRIGGERED, (var1 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(TRIGGERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TRIGGERED);
    }
}

