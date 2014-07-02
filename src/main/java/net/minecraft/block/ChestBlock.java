package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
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
        Block var6 = var1.getBlockState(var2.north()).getBlock();
        Block var7 = var1.getBlockState(var2.south()).getBlock();
        Block var8 = var1.getBlockState(var2.west()).getBlock();
        Block var9 = var1.getBlockState(var2.east()).getBlock();
        Direction var10 = Direction.byIdHorizontal(MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3).getOpposite();
        var3 = var3.set(FACING, var10);
        if (var6 != this && var7 != this && var8 != this && var9 != this) {
            var1.setBlockState(var2, var3, 3);
        } else {
            if ((var6 == this || var7 == this) && (var10 == Direction.WEST || var10 == Direction.EAST)) {
                if (var6 == this) {
                    var1.setBlockState(var2.north(), var3, 3);
                } else {
                    var1.setBlockState(var2.south(), var3, 3);
                }

                var1.setBlockState(var2, var3, 3);
            }

            if ((var8 == this || var9 == this) && (var10 == Direction.NORTH || var10 == Direction.SOUTH)) {
                if (var8 == this) {
                    var1.setBlockState(var2.west(), var3, 3);
                } else {
                    var1.setBlockState(var2.east(), var3, 3);
                }

                var1.setBlockState(var2, var3, 3);
            }
        }

        if (var5.hasCustomHoverName()) {
            ((ChestBlockEntity)var1.getBlockEntity(var2)).setCustomName(var5.getHoverName());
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
        Direction var8;
        if (var4.getBlock() == this || var5.getBlock() == this) {
            BlockPos var14 = var4.getBlock() == this ? var2.north() : var2.south();
            BlockState var15 = var1.getBlockState(var14.west());
            BlockState var16 = var1.getBlockState(var14.east());
            var8 = Direction.EAST;
            Direction var17;
            if (var4.getBlock() == this) {
                var17 = (Direction)var4.get(FACING);
            } else {
                var17 = (Direction)var5.get(FACING);
            }

            if (var17 == Direction.WEST) {
                var8 = Direction.WEST;
            }

            if ((var6.getBlock().isOpaque() || var15.getBlock().isOpaque()) && !var7.getBlock().isOpaque() && !var16.getBlock().isOpaque()) {
                var8 = Direction.EAST;
            }

            if ((var7.getBlock().isOpaque() || var16.getBlock().isOpaque()) && !var6.getBlock().isOpaque() && !var15.getBlock().isOpaque()) {
                var8 = Direction.WEST;
            }
        } else if (var6.getBlock() != this && var7.getBlock() != this) {
            var8 = Direction.SOUTH;
            if (var4.getBlock().isOpaque() && !var5.getBlock().isOpaque()) {
                var8 = Direction.SOUTH;
            }

            if (var5.getBlock().isOpaque() && !var4.getBlock().isOpaque()) {
                var8 = Direction.NORTH;
            }

            if (var6.getBlock().isOpaque() && !var7.getBlock().isOpaque()) {
                var8 = Direction.EAST;
            }

            if (var7.getBlock().isOpaque() && !var6.getBlock().isOpaque()) {
                var8 = Direction.WEST;
            }
        } else {
            BlockPos var9 = var6.getBlock() == this ? var2.west() : var2.east();
            BlockState var10 = var1.getBlockState(var9.north());
            BlockState var11 = var1.getBlockState(var9.south());
            var8 = Direction.SOUTH;
            Direction var12;
            if (var6.getBlock() == this) {
                var12 = (Direction)var6.get(FACING);
            } else {
                var12 = (Direction)var7.get(FACING);
            }

            if (var12 == Direction.NORTH) {
                var8 = Direction.NORTH;
            }

            if ((var4.getBlock().isOpaque() || var10.getBlock().isOpaque()) && !var5.getBlock().isOpaque() && !var11.getBlock().isOpaque()) {
                var8 = Direction.SOUTH;
            }

            if ((var5.getBlock().isOpaque() || var11.getBlock().isOpaque()) && !var4.getBlock().isOpaque() && !var10.getBlock().isOpaque()) {
                var8 = Direction.NORTH;
            }
        }

        var3 = var3.set(FACING, var8);
        var1.setBlockState(var2, var3, 3);
        return var3;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        int var3 = 0;
        if (var1.getBlockState(var2.west()).getBlock() == this) {
            var3++;
        }

        if (var1.getBlockState(var2.east()).getBlock() == this) {
            var3++;
        }

        if (var1.getBlockState(var2.north()).getBlock() == this) {
            var3++;
        }

        if (var1.getBlockState(var2.south()).getBlock() == this) {
            var3++;
        }

        if (var3 > 1) {
            return false;
        } else if (this.isDoubleChest(var1, var2.west())) {
            return false;
        } else if (this.isDoubleChest(var1, var2.east())) {
            return false;
        } else {
            return this.isDoubleChest(var1, var2.north()) ? false : !this.isDoubleChest(var1, var2.south());
        }
    }

    private boolean isDoubleChest(World var1, BlockPos var2) {
        if (var1.getBlockState(var2).getBlock() != this) {
            return false;
        } else if (var1.getBlockState(var2.west()).getBlock() == this) {
            return true;
        } else if (var1.getBlockState(var2.east()).getBlock() == this) {
            return true;
        } else {
            return var1.getBlockState(var2.north()).getBlock() == this ? true : var1.getBlockState(var2.south()).getBlock() == this;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        super.neighborChanged(var1, var2, var3, var4);
        ChestBlockEntity var5 = (ChestBlockEntity)var1.getBlockEntity(var2);
        if (var5 != null) {
            var5.clearBlockCache();
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        ChestBlockEntity var4 = (ChestBlockEntity)var1.getBlockEntity(var2);
        if (var4 != null) {
            for (int var5 = 0; var5 < var4.getSize(); var5++) {
                ItemStack var6 = var4.getItem(var5);
                if (var6 != null) {
                    float var7 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var8 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var6.size > 0) {
                        int var10 = this.random.nextInt(21) + 10;
                        if (var10 > var6.size) {
                            var10 = var6.size;
                        }

                        var6.size -= var10;
                        ItemEntity var11 = new ItemEntity(
                            var1, var2.getX() + var7, var2.getY() + var8, var2.getZ() + var9, new ItemStack(var6.getItem(), var10, var6.getMetadata())
                        );
                        float var12 = 0.05F;
                        var11.velocityX = this.random.nextGaussian() * var12;
                        var11.velocityY = this.random.nextGaussian() * var12 + 0.2F;
                        var11.velocityZ = this.random.nextGaussian() * var12;
                        if (var6.hasNbt()) {
                            var11.getItem().setNbt((NbtCompound)var6.getNbt().copy());
                        }

                        var1.addEntity(var11);
                    }
                }
            }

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
        return this.defaultState().set(FACING, Direction.byId(var1));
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

