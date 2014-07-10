package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ChestBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    private final Random random = new Random();
    public final int type;

    protected ChestBlock(int var1) {
        super(Material.WOOD);
        this.type = var1;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH);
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
    public int getRenderType() {
        return 2;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        if (var1.getBlockState(var2.north()).getBlock() == this) {
            this.setShape(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlockState(var2.south()).getBlock() == this) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
        } else if (var1.getBlockState(var2.west()).getBlock() == this) {
            this.setShape(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlockState(var2.east()).getBlock() == this) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
        } else {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.updateState(var1, var2, var3);

        for (Direction var5 : Direction__Plane.HORIZONTAL) {
            BlockPos var6 = var2.offset(var5);
            BlockState var7 = var1.getBlockState(var6);
            if (var7.getBlock() == this) {
                this.updateState(var1, var6, var7);
            }
        }
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        Direction var6 = Direction.byIdHorizontal(MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3).getOpposite();
        var3 = var3.set(FACING, var6);
        BlockPos var7 = var2.north();
        BlockPos var8 = var2.south();
        BlockPos var9 = var2.west();
        BlockPos var10 = var2.east();
        boolean var11 = this == var1.getBlockState(var7).getBlock();
        boolean var12 = this == var1.getBlockState(var8).getBlock();
        boolean var13 = this == var1.getBlockState(var9).getBlock();
        boolean var14 = this == var1.getBlockState(var10).getBlock();
        if (!var11 && !var12 && !var13 && !var14) {
            var1.setBlockState(var2, var3, 3);
        } else if (var6.getAxis() != Direction__Axis.X || !var11 && !var12) {
            if (var6.getAxis() == Direction__Axis.Z && (var13 || var14)) {
                if (var13) {
                    var1.setBlockState(var9, var3, 3);
                } else {
                    var1.setBlockState(var10, var3, 3);
                }

                var1.setBlockState(var2, var3, 3);
            }
        } else {
            if (var11) {
                var1.setBlockState(var7, var3, 3);
            } else {
                var1.setBlockState(var8, var3, 3);
            }

            var1.setBlockState(var2, var3, 3);
        }

        if (var5.hasCustomHoverName()) {
            BlockEntity var15 = var1.getBlockEntity(var2);
            if (var15 instanceof ChestBlockEntity) {
                ((ChestBlockEntity)var15).setCustomName(var5.getHoverName());
            }
        }
    }

    public BlockState updateState(World var1, BlockPos var2, BlockState var3) {
        if (var1.isClient) {
            return var3;
        }

        BlockState var4 = var1.getBlockState(var2.north());
        BlockState var5 = var1.getBlockState(var2.south());
        BlockState var6 = var1.getBlockState(var2.west());
        BlockState var7 = var1.getBlockState(var2.east());
        Block var9 = var4.getBlock();
        Block var10 = var5.getBlock();
        Block var11 = var6.getBlock();
        Block var12 = var7.getBlock();
        Direction var8;
        if (var9 != this && var10 != this) {
            boolean var22 = var9.isOpaque();
            boolean var23 = var10.isOpaque();
            if (var11 != this && var12 != this) {
                var8 = (Direction)var3.get(FACING);
                if (var8 == Direction.NORTH && var22 && !var23) {
                    var8 = Direction.SOUTH;
                } else if (var8 == Direction.SOUTH && var23 && !var22) {
                    var8 = Direction.NORTH;
                } else if (var8 == Direction.WEST && var11.isOpaque() && !var12.isOpaque()) {
                    var8 = Direction.EAST;
                } else if (var8 == Direction.EAST && var12.isOpaque() && !var11.isOpaque()) {
                    var8 = Direction.WEST;
                }
            } else {
                BlockPos var24 = var11 == this ? var2.west() : var2.east();
                BlockState var25 = var1.getBlockState(var24.north());
                BlockState var26 = var1.getBlockState(var24.south());
                var8 = Direction.SOUTH;
                Direction var27;
                if (var11 == this) {
                    var27 = (Direction)var6.get(FACING);
                } else {
                    var27 = (Direction)var7.get(FACING);
                }

                if (var27 == Direction.NORTH) {
                    var8 = Direction.NORTH;
                }

                Block var19 = var25.getBlock();
                Block var20 = var26.getBlock();
                if ((var22 || var19.isOpaque()) && !var23 && !var20.isOpaque()) {
                    var8 = Direction.SOUTH;
                }

                if ((var23 || var20.isOpaque()) && !var22 && !var19.isOpaque()) {
                    var8 = Direction.NORTH;
                }
            }
        } else {
            BlockPos var13 = var9 == this ? var2.north() : var2.south();
            BlockState var14 = var1.getBlockState(var13.west());
            BlockState var15 = var1.getBlockState(var13.east());
            var8 = Direction.EAST;
            Direction var16;
            if (var9 == this) {
                var16 = (Direction)var4.get(FACING);
            } else {
                var16 = (Direction)var5.get(FACING);
            }

            if (var16 == Direction.WEST) {
                var8 = Direction.WEST;
            }

            Block var17 = var14.getBlock();
            Block var18 = var15.getBlock();
            if ((var11.isOpaque() || var17.isOpaque()) && !var12.isOpaque() && !var18.isOpaque()) {
                var8 = Direction.EAST;
            }

            if ((var12.isOpaque() || var18.isOpaque()) && !var11.isOpaque() && !var17.isOpaque()) {
                var8 = Direction.WEST;
            }
        }

        var3 = var3.set(FACING, var8);
        var1.setBlockState(var2, var3, 3);
        return var3;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        int var3 = 0;
        BlockPos var4 = var2.west();
        BlockPos var5 = var2.east();
        BlockPos var6 = var2.north();
        BlockPos var7 = var2.south();
        if (var1.getBlockState(var4).getBlock() == this) {
            var3++;
        }

        if (var1.getBlockState(var5).getBlock() == this) {
            var3++;
        }

        if (var1.getBlockState(var6).getBlock() == this) {
            var3++;
        }

        if (var1.getBlockState(var7).getBlock() == this) {
            var3++;
        }

        if (var3 > 1) {
            return false;
        } else if (this.isDoubleChest(var1, var4)) {
            return false;
        } else if (this.isDoubleChest(var1, var5)) {
            return false;
        } else {
            return this.isDoubleChest(var1, var6) ? false : !this.isDoubleChest(var1, var7);
        }
    }

    private boolean isDoubleChest(World var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock() != this) {
            return false;
        }

        for (Direction var4 : Direction__Plane.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var4)).getBlock() == this) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborChanged(var1, var2, var3, var4);
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof ChestBlockEntity) {
            var5.clearBlockCache();
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof Inventory) {
            InventoryUtils.dropItems(var1, var2, (Inventory)var4);
            var1.updateNeighborComparators(var2, this);
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        LockableMenuProvider var9 = this.getInventory(var1, var2);
        if (var9 != null) {
            var4.openChestMenu(var9);
        }

        return true;
    }

    public LockableMenuProvider getInventory(World var1, BlockPos var2) {
        MenuProvider var3 = (ChestBlockEntity)var1.getBlockEntity(var2);
        if (var3 == null) {
            return null;
        }

        if (var1.getBlockState(var2.up()).getBlock().isSolid()) {
            return null;
        }

        if (isLockedByOcelot(var1, var2)) {
            return null;
        }

        if (var1.getBlockState(var2.west()).getBlock() != this
            || !var1.getBlockState(var2.west().up()).getBlock().isSolid() && !isLockedByOcelot(var1, var2.west())) {
            if (var1.getBlockState(var2.east()).getBlock() != this
                || !var1.getBlockState(var2.east().up()).getBlock().isSolid() && !isLockedByOcelot(var1, var2.east())) {
                if (var1.getBlockState(var2.north()).getBlock() != this
                    || !var1.getBlockState(var2.north().up()).getBlock().isSolid() && !isLockedByOcelot(var1, var2.north())) {
                    if (var1.getBlockState(var2.south()).getBlock() != this
                        || !var1.getBlockState(var2.south().up()).getBlock().isSolid() && !isLockedByOcelot(var1, var2.south())) {
                        if (var1.getBlockState(var2.west()).getBlock() == this) {
                            var3 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2.west()), var3);
                        }

                        if (var1.getBlockState(var2.east()).getBlock() == this) {
                            var3 = new DoubleInventory("container.chestDouble", var3, (ChestBlockEntity)var1.getBlockEntity(var2.east()));
                        }

                        if (var1.getBlockState(var2.north()).getBlock() == this) {
                            var3 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2.north()), var3);
                        }

                        if (var1.getBlockState(var2.south()).getBlock() == this) {
                            var3 = new DoubleInventory("container.chestDouble", var3, (ChestBlockEntity)var1.getBlockEntity(var2.south()));
                        }

                        return var3;
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new ChestBlockEntity();
    }

    @Override
    public boolean isSignalSource() {
        return this.type == 1;
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!this.isSignalSource()) {
            return 0;
        }

        int var5 = 0;
        BlockEntity var6 = var1.getBlockEntity(var2);
        if (var6 instanceof ChestBlockEntity) {
            var5 = ((ChestBlockEntity)var6).viewerCount;
        }

        return MathHelper.clamp(var5, 0, 15);
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var4 == Direction.UP ? this.getSignal(var1, var2, var3, var4) : 0;
    }

    private static boolean isLockedByOcelot(World var0, BlockPos var1) {
        for (Entity var3 : var0.getEntitiesOfType(
            OcelotEntity.class, new Box(var1.getX(), var1.getY() + 1, var1.getZ(), var1.getX() + 1, var1.getY() + 2, var1.getZ() + 1)
        )) {
            OcelotEntity var4 = (OcelotEntity)var3;
            if (var4.isSitting()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal(this.getInventory(var1, var2));
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        Direction var2 = Direction.byId(var1);
        if (var2.getAxis() == Direction__Axis.Y) {
            var2 = Direction.NORTH;
        }

        return this.defaultState().set(FACING, var2);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

