package net.minecraft.block;

import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.LockableScreenHandlerFactory;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class ChestBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    /**
     * 0 = normal
     * 1 = trapped
     */
    public final int type;

    protected ChestBlock(int var1) {
        super(Material.WOOD);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        this.type = var1;
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 2;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        if (var1.getBlockState(var2.north()).getBlock() == this) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlockState(var2.south()).getBlock() == this) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
        } else if (var1.getBlockState(var2.west()).getBlock() == this) {
            this.setBoundingBox(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlockState(var2.east()).getBlock() == this) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
        } else {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.getNearbyChest(var1, var2, var3);

        for (Direction var5 : class_2560.HORIZONTAL) {
            BlockPos var6 = var2.offset(var5);
            BlockState var7 = var1.getBlockState(var6);
            if (var7.getBlock() == this) {
                this.getNearbyChest(var1, var6, var7);
            }
        }
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        Direction var6 = Direction.fromHorizontal(MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3).getOpposite();
        var3 = var3.with(FACING, var6);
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
        } else if (var6.method_10538() != class_2558.X || !var11 && !var12) {
            if (var6.method_10538() == class_2558.Z && (var13 || var14)) {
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

        if (var5.hasCustomName()) {
            BlockEntity var15 = var1.getBlockEntity(var2);
            if (var15 instanceof ChestBlockEntity) {
                ((ChestBlockEntity)var15).setTranslationKeyName(var5.getCustomName());
            }
        }
    }

    public BlockState getNearbyChest(World var1, BlockPos var2, BlockState var3) {
        if (var1.isClient) {
            return var3;
        }

        BlockState var4 = var1.getBlockState(var2.north());
        BlockState var5 = var1.getBlockState(var2.south());
        BlockState var6 = var1.getBlockState(var2.west());
        BlockState var7 = var1.getBlockState(var2.east());
        Direction var8 = (Direction)var3.get(FACING);
        Block var9 = var4.getBlock();
        Block var10 = var5.getBlock();
        Block var11 = var6.getBlock();
        Block var12 = var7.getBlock();
        if (var9 != this && var10 != this) {
            boolean var22 = var9.isFullBlock();
            boolean var23 = var10.isFullBlock();
            if (var11 == this || var12 == this) {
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
                if ((var22 || var19.isFullBlock()) && !var23 && !var20.isFullBlock()) {
                    var8 = Direction.SOUTH;
                }

                if ((var23 || var20.isFullBlock()) && !var22 && !var19.isFullBlock()) {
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
            if ((var11.isFullBlock() || var17.isFullBlock()) && !var12.isFullBlock() && !var18.isFullBlock()) {
                var8 = Direction.EAST;
            }

            if ((var12.isFullBlock() || var18.isFullBlock()) && !var11.isFullBlock() && !var17.isFullBlock()) {
                var8 = Direction.WEST;
            }
        }

        var3 = var3.with(FACING, var8);
        var1.setBlockState(var2, var3, 3);
        return var3;
    }

    public BlockState changeFacing(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = null;

        for (Direction var6 : class_2560.HORIZONTAL) {
            BlockState var7 = var1.getBlockState(var2.offset(var6));
            if (var7.getBlock() == this) {
                return var3;
            }

            if (var7.getBlock().isFullBlock()) {
                if (var4 != null) {
                    var4 = null;
                    break;
                }

                var4 = var6;
            }
        }

        if (var4 != null) {
            return var3.with(FACING, var4.getOpposite());
        }

        Direction var8 = (Direction)var3.get(FACING);
        if (var1.getBlockState(var2.offset(var8)).getBlock().isFullBlock()) {
            var8 = var8.getOpposite();
        }

        if (var1.getBlockState(var2.offset(var8)).getBlock().isFullBlock()) {
            var8 = var8.rotateYClockwise();
        }

        if (var1.getBlockState(var2.offset(var8)).getBlock().isFullBlock()) {
            var8 = var8.getOpposite();
        }

        return var3.with(FACING, var8);
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        int var3 = 0;
        BlockPos var4 = var2.west();
        BlockPos var5 = var2.east();
        BlockPos var6 = var2.north();
        BlockPos var7 = var2.south();
        if (var1.getBlockState(var4).getBlock() == this) {
            if (this.isSurroundedBySameType(var1, var4)) {
                return false;
            }

            var3++;
        }

        if (var1.getBlockState(var5).getBlock() == this) {
            if (this.isSurroundedBySameType(var1, var5)) {
                return false;
            }

            var3++;
        }

        if (var1.getBlockState(var6).getBlock() == this) {
            if (this.isSurroundedBySameType(var1, var6)) {
                return false;
            }

            var3++;
        }

        if (var1.getBlockState(var7).getBlock() == this) {
            if (this.isSurroundedBySameType(var1, var7)) {
                return false;
            }

            var3++;
        }

        return var3 <= 1;
    }

    private boolean isSurroundedBySameType(World var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock() != this) {
            return false;
        }

        for (Direction var4 : class_2560.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var4)).getBlock() == this) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborUpdate(var1, var2, var3, var4);
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof ChestBlockEntity) {
            var5.resetBlock();
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof Inventory) {
            ItemScatterer.spawn(var1, var2, (Inventory)var4);
            var1.updateHorizontalAdjacent(var2, this);
        }

        super.onBreaking(var1, var2, var3);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        LockableScreenHandlerFactory var9 = this.createScreenHandlerFactory(var1, var2);
        if (var9 != null) {
            var4.openInventory(var9);
            if (this.type == 0) {
                var4.incrementStat(Stats.CHEST_OPENED);
            } else if (this.type == 1) {
                var4.incrementStat(Stats.TRAPPED_CHEST_TRIGGERED);
            }
        }

        return true;
    }

    public LockableScreenHandlerFactory createScreenHandlerFactory(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        if (!(var3 instanceof ChestBlockEntity)) {
            return null;
        }

        NamedScreenHandlerFactory var4 = (ChestBlockEntity)var3;
        if (this.isChestBlocked(var1, var2)) {
            return null;
        }

        for (Direction var6 : class_2560.HORIZONTAL) {
            BlockPos var7 = var2.offset(var6);
            Block var8 = var1.getBlockState(var7).getBlock();
            if (var8 == this) {
                if (this.isChestBlocked(var1, var7)) {
                    return null;
                }

                BlockEntity var9 = var1.getBlockEntity(var7);
                if (var9 instanceof ChestBlockEntity) {
                    if (var6 != Direction.WEST && var6 != Direction.NORTH) {
                        var4 = new DoubleInventory("container.chestDouble", var4, (ChestBlockEntity)var9);
                    } else {
                        var4 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var9, var4);
                    }
                }
            }
        }

        return var4;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new ChestBlockEntity();
    }

    @Override
    public boolean emitsRedstonePower() {
        return this.type == 1;
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!this.emitsRedstonePower()) {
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
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var4 == Direction.UP ? this.getWeakRedstonePower(var1, var2, var3, var4) : 0;
    }

    private boolean isChestBlocked(World var1, BlockPos var2) {
        return this.isUnderSolidBlock(var1, var2) || this.hasCatOnTop(var1, var2);
    }

    private boolean isUnderSolidBlock(World var1, BlockPos var2) {
        return var1.getBlockState(var2.up()).getBlock().isFullCube();
    }

    private boolean hasCatOnTop(World var1, BlockPos var2) {
        for (Entity var4 : var1.getEntitiesInBox(
            OcelotEntity.class, new Box(var2.getX(), var2.getY() + 1, var2.getZ(), var2.getX() + 1, var2.getY() + 2, var2.getZ() + 1)
        )) {
            OcelotEntity var5 = (OcelotEntity)var4;
            if (var5.isSitting()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        return ScreenHandler.calculateComparatorOutput(this.createScreenHandlerFactory(var1, var2));
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2 = Direction.getById(var1);
        if (var2.method_10538() == class_2558.Y) {
            var2 = Direction.NORTH;
        }

        return this.getDefaultState().with(FACING, var2);
    }

    @Override
    public int getData(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING);
    }
}

