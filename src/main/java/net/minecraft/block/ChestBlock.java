package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.texture.SpriteRegistry;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ChestBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new ChestBlock__81688690());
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
        if (var1.getBlock(var2.north()) == this) {
            this.setShape(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlock(var2.south()) == this) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
        } else if (var1.getBlock(var2.west()) == this) {
            this.setShape(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlock(var2.east()) == this) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
        } else {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        this.updateState(var1, var2);
        Block var3 = var1.getBlock(var2.north());
        Block var4 = var1.getBlock(var2.south());
        Block var5 = var1.getBlock(var2.west());
        Block var6 = var1.getBlock(var2.east());
        if (var3 == this) {
            this.updateState(var1, var2.north());
        }

        if (var4 == this) {
            this.updateState(var1, var2.south());
        }

        if (var5 == this) {
            this.updateState(var1, var2.west());
        }

        if (var6 == this) {
            this.updateState(var1, var2.east());
        }
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        Block var5 = var1.getBlock(var2.north());
        Block var6 = var1.getBlock(var2.south());
        Block var7 = var1.getBlock(var2.west());
        Block var8 = var1.getBlock(var2.east());
        Direction var9 = Direction.DOWN;
        int var10 = MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var10 == 0) {
            var9 = Direction.NORTH;
        }

        if (var10 == 1) {
            var9 = Direction.EAST;
        }

        if (var10 == 2) {
            var9 = Direction.SOUTH;
        }

        if (var10 == 3) {
            var9 = Direction.WEST;
        }

        if (var5 != this && var6 != this && var7 != this && var8 != this) {
            var1.setBlockMetadata(var2, var9.getId(), 3);
        } else {
            if ((var5 == this || var6 == this) && (var9 == Direction.WEST || var9 == Direction.EAST)) {
                if (var5 == this) {
                    var1.setBlockMetadata(var2.north(), var9.getId(), 3);
                } else {
                    var1.setBlockMetadata(var2.south(), var9.getId(), 3);
                }

                var1.setBlockMetadata(var2, var9.getId(), 3);
            }

            if ((var7 == this || var8 == this) && (var9 == Direction.NORTH || var9 == Direction.SOUTH)) {
                if (var7 == this) {
                    var1.setBlockMetadata(var2.west(), var9.getId(), 3);
                } else {
                    var1.setBlockMetadata(var2.east(), var9.getId(), 3);
                }

                var1.setBlockMetadata(var2, var9.getId(), 3);
            }
        }

        if (var4.hasCustomHoverName()) {
            ((ChestBlockEntity)var1.getBlockEntity(var2)).setCustomName(var4.getHoverName());
        }
    }

    public void updateState(World var1, BlockPos var2) {
        if (!var1.isClient) {
            Block var3 = var1.getBlock(var2.north());
            Block var4 = var1.getBlock(var2.south());
            Block var5 = var1.getBlock(var2.west());
            Block var6 = var1.getBlock(var2.east());
            byte var7 = 4;
            if (var3 != this && var4 != this) {
                if (var5 != this && var6 != this) {
                    var7 = 3;
                    if (var3.isOpaque() && !var4.isOpaque()) {
                        var7 = 3;
                    }

                    if (var4.isOpaque() && !var3.isOpaque()) {
                        var7 = 2;
                    }

                    if (var5.isOpaque() && !var6.isOpaque()) {
                        var7 = 5;
                    }

                    if (var6.isOpaque() && !var5.isOpaque()) {
                        var7 = 4;
                    }
                } else {
                    BlockPos var13 = var5 == this ? var2.west() : var2.east();
                    Block var14 = var1.getBlock(var13.north());
                    Block var15 = var1.getBlock(var13.south());
                    var7 = 3;
                    int var17 = -1;
                    if (var5 == this) {
                        var17 = var1.getBlockMetadata(var2.west());
                    } else {
                        var17 = var1.getBlockMetadata(var2.east());
                    }

                    if (var17 == 2) {
                        var7 = 2;
                    }

                    if ((var3.isOpaque() || var14.isOpaque()) && !var4.isOpaque() && !var15.isOpaque()) {
                        var7 = 3;
                    }

                    if ((var4.isOpaque() || var15.isOpaque()) && !var3.isOpaque() && !var14.isOpaque()) {
                        var7 = 2;
                    }
                }
            } else {
                BlockPos var8 = var3 == this ? var2.north() : var2.south();
                Block var9 = var1.getBlock(var8.west());
                Block var10 = var1.getBlock(var8.east());
                var7 = 5;
                int var11 = -1;
                if (var3 == this) {
                    var11 = var1.getBlockMetadata(var2.north());
                } else {
                    var11 = var1.getBlockMetadata(var2.south());
                }

                if (var11 == 4) {
                    var7 = 4;
                }

                if ((var5.isOpaque() || var9.isOpaque()) && !var6.isOpaque() && !var10.isOpaque()) {
                    var7 = 5;
                }

                if ((var6.isOpaque() || var10.isOpaque()) && !var5.isOpaque() && !var9.isOpaque()) {
                    var7 = 4;
                }
            }

            var1.setBlockMetadata(var2, var7, 3);
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        int var3 = 0;
        if (var1.getBlock(var2.west()) == this) {
            var3++;
        }

        if (var1.getBlock(var2.east()) == this) {
            var3++;
        }

        if (var1.getBlock(var2.north()) == this) {
            var3++;
        }

        if (var1.getBlock(var2.south()) == this) {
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
        if (var1.getBlock(var2) != this) {
            return false;
        } else if (var1.getBlock(var2.west()) == this) {
            return true;
        } else if (var1.getBlock(var2.east()) == this) {
            return true;
        } else {
            return var1.getBlock(var2.north()) == this ? true : var1.getBlock(var2.south()) == this;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        super.neighborChanged(var1, var2, var3);
        ChestBlockEntity var4 = (ChestBlockEntity)var1.getBlockEntity(var2);
        if (var4 != null) {
            var4.clearBlockCache();
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        ChestBlockEntity var5 = (ChestBlockEntity)var1.getBlockEntity(var2);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.getSize(); var6++) {
                ItemStack var7 = var5.getItem(var6);
                if (var7 != null) {
                    float var8 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var7.size > 0) {
                        int var11 = this.random.nextInt(21) + 10;
                        if (var11 > var7.size) {
                            var11 = var7.size;
                        }

                        var7.size -= var11;
                        ItemEntity var12 = new ItemEntity(
                            var1, var2.getX() + var8, var2.getY() + var9, var2.getZ() + var10, new ItemStack(var7.getItem(), var11, var7.getMetadata())
                        );
                        float var13 = 0.05F;
                        var12.velocityX = this.random.nextGaussian() * var13;
                        var12.velocityY = this.random.nextGaussian() * var13 + 0.2F;
                        var12.velocityZ = this.random.nextGaussian() * var13;
                        if (var7.hasNbt()) {
                            var12.getItem().setNbt((NbtCompound)var7.getNbt().copy());
                        }

                        var1.addEntity(var12);
                    }
                }
            }

            var1.updateNeighborComparators(var2, var3);
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        LockableMenuProvider var8 = this.getInventory(var1, var2);
        if (var8 != null) {
            var3.openChestMenu(var8);
        }

        return true;
    }

    public LockableMenuProvider getInventory(World var1, BlockPos var2) {
        MenuProvider var3 = (ChestBlockEntity)var1.getBlockEntity(var2);
        if (var3 == null) {
            return null;
        }

        if (var1.getBlock(var2.up()).isSolid()) {
            return null;
        }

        if (isLockedByOcelot(var1, var2)) {
            return null;
        }

        if (var1.getBlock(var2.west()) != this || !var1.getBlock(var2.west().up()).isSolid() && !isLockedByOcelot(var1, var2.west())) {
            if (var1.getBlock(var2.east()) != this || !var1.getBlock(var2.east().up()).isSolid() && !isLockedByOcelot(var1, var2.east())) {
                if (var1.getBlock(var2.north()) != this || !var1.getBlock(var2.north().up()).isSolid() && !isLockedByOcelot(var1, var2.north())) {
                    if (var1.getBlock(var2.south()) != this || !var1.getBlock(var2.south().up()).isSolid() && !isLockedByOcelot(var1, var2.south())) {
                        if (var1.getBlock(var2.west()) == this) {
                            var3 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2.west()), var3);
                        }

                        if (var1.getBlock(var2.east()) == this) {
                            var3 = new DoubleInventory("container.chestDouble", var3, (ChestBlockEntity)var1.getBlockEntity(var2.east()));
                        }

                        if (var1.getBlock(var2.north()) == this) {
                            var3 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2.north()), var3);
                        }

                        if (var1.getBlock(var2.south()) == this) {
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
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        if (!this.isSignalSource()) {
            return 0;
        }

        int var4 = 0;
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof ChestBlockEntity) {
            var4 = ((ChestBlockEntity)var5).viewerCount;
        }

        return MathHelper.clamp(var4, 0, 15);
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? this.getSignal(var1, var2, var3) : 0;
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
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        return InventoryMenu.getAnalogSignal(this.getInventory(var1, var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("planks_oak");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, Direction.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

