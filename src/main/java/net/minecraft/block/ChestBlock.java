package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ChestBlock extends BlockWithBlockEntity {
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
        return 22;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4 - 1) == this) {
            this.setShape(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlock(var2, var3, var4 + 1) == this) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
        } else if (var1.getBlock(var2 - 1, var3, var4) == this) {
            this.setShape(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlock(var2 + 1, var3, var4) == this) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
        } else {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateState(var1, var2, var3, var4);
        Block var5 = var1.getBlock(var2, var3, var4 - 1);
        Block var6 = var1.getBlock(var2, var3, var4 + 1);
        Block var7 = var1.getBlock(var2 - 1, var3, var4);
        Block var8 = var1.getBlock(var2 + 1, var3, var4);
        if (var5 == this) {
            this.updateState(var1, var2, var3, var4 - 1);
        }

        if (var6 == this) {
            this.updateState(var1, var2, var3, var4 + 1);
        }

        if (var7 == this) {
            this.updateState(var1, var2 - 1, var3, var4);
        }

        if (var8 == this) {
            this.updateState(var1, var2 + 1, var3, var4);
        }
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        Block var7 = var1.getBlock(var2, var3, var4 - 1);
        Block var8 = var1.getBlock(var2, var3, var4 + 1);
        Block var9 = var1.getBlock(var2 - 1, var3, var4);
        Block var10 = var1.getBlock(var2 + 1, var3, var4);
        byte var11 = 0;
        int var12 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var12 == 0) {
            var11 = 2;
        }

        if (var12 == 1) {
            var11 = 5;
        }

        if (var12 == 2) {
            var11 = 3;
        }

        if (var12 == 3) {
            var11 = 4;
        }

        if (var7 != this && var8 != this && var9 != this && var10 != this) {
            var1.setBlockMetadata(var2, var3, var4, var11, 3);
        } else {
            if ((var7 == this || var8 == this) && (var11 == 4 || var11 == 5)) {
                if (var7 == this) {
                    var1.setBlockMetadata(var2, var3, var4 - 1, var11, 3);
                } else {
                    var1.setBlockMetadata(var2, var3, var4 + 1, var11, 3);
                }

                var1.setBlockMetadata(var2, var3, var4, var11, 3);
            }

            if ((var9 == this || var10 == this) && (var11 == 2 || var11 == 3)) {
                if (var9 == this) {
                    var1.setBlockMetadata(var2 - 1, var3, var4, var11, 3);
                } else {
                    var1.setBlockMetadata(var2 + 1, var3, var4, var11, 3);
                }

                var1.setBlockMetadata(var2, var3, var4, var11, 3);
            }
        }

        if (var6.hasCustomHoverName()) {
            ((ChestBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getHoverName());
        }
    }

    public void updateState(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            Block var5 = var1.getBlock(var2, var3, var4 - 1);
            Block var6 = var1.getBlock(var2, var3, var4 + 1);
            Block var7 = var1.getBlock(var2 - 1, var3, var4);
            Block var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 4;
            if (var5 != this && var6 != this) {
                if (var7 != this && var8 != this) {
                    var9 = 3;
                    if (isOpaqueCube(var5) && !isOpaqueCube(var6)) {
                        var9 = 3;
                    }

                    if (isOpaqueCube(var6) && !isOpaqueCube(var5)) {
                        var9 = 2;
                    }

                    if (isOpaqueCube(var7) && !isOpaqueCube(var8)) {
                        var9 = 5;
                    }

                    if (isOpaqueCube(var8) && !isOpaqueCube(var7)) {
                        var9 = 4;
                    }
                } else {
                    int var16 = var7 == this ? var2 - 1 : var2 + 1;
                    Block var17 = var1.getBlock(var16, var3, var4 - 1);
                    int var18 = var7 == this ? var2 - 1 : var2 + 1;
                    Block var19 = var1.getBlock(var18, var3, var4 + 1);
                    var9 = 3;
                    int var21 = -1;
                    if (var7 == this) {
                        var21 = var1.getBlockMetadata(var2 - 1, var3, var4);
                    } else {
                        var21 = var1.getBlockMetadata(var2 + 1, var3, var4);
                    }

                    if (var21 == 2) {
                        var9 = 2;
                    }

                    if ((isOpaqueCube(var5) || isOpaqueCube(var17)) && !isOpaqueCube(var6) && !isOpaqueCube(var19)) {
                        var9 = 3;
                    }

                    if ((isOpaqueCube(var6) || isOpaqueCube(var19)) && !isOpaqueCube(var5) && !isOpaqueCube(var17)) {
                        var9 = 2;
                    }
                }
            } else {
                int var10 = var5 == this ? var4 - 1 : var4 + 1;
                Block var11 = var1.getBlock(var2 - 1, var3, var10);
                int var12 = var5 == this ? var4 - 1 : var4 + 1;
                Block var13 = var1.getBlock(var2 + 1, var3, var12);
                var9 = 5;
                int var14 = -1;
                if (var5 == this) {
                    var14 = var1.getBlockMetadata(var2, var3, var4 - 1);
                } else {
                    var14 = var1.getBlockMetadata(var2, var3, var4 + 1);
                }

                if (var14 == 4) {
                    var9 = 4;
                }

                if ((isOpaqueCube(var7) || isOpaqueCube(var11)) && !isOpaqueCube(var8) && !isOpaqueCube(var13)) {
                    var9 = 5;
                }

                if ((isOpaqueCube(var8) || isOpaqueCube(var13)) && !isOpaqueCube(var7) && !isOpaqueCube(var11)) {
                    var9 = 4;
                }
            }

            var1.setBlockMetadata(var2, var3, var4, var9, 3);
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        int var5 = 0;
        if (var1.getBlock(var2 - 1, var3, var4) == this) {
            var5++;
        }

        if (var1.getBlock(var2 + 1, var3, var4) == this) {
            var5++;
        }

        if (var1.getBlock(var2, var3, var4 - 1) == this) {
            var5++;
        }

        if (var1.getBlock(var2, var3, var4 + 1) == this) {
            var5++;
        }

        if (var5 > 1) {
            return false;
        } else if (this.isDoubleChest(var1, var2 - 1, var3, var4)) {
            return false;
        } else if (this.isDoubleChest(var1, var2 + 1, var3, var4)) {
            return false;
        } else {
            return this.isDoubleChest(var1, var2, var3, var4 - 1) ? false : !this.isDoubleChest(var1, var2, var3, var4 + 1);
        }
    }

    private boolean isDoubleChest(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) != this) {
            return false;
        } else if (var1.getBlock(var2 - 1, var3, var4) == this) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3, var4) == this) {
            return true;
        } else {
            return var1.getBlock(var2, var3, var4 - 1) == this ? true : var1.getBlock(var2, var3, var4 + 1) == this;
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        super.neighborChanged(var1, var2, var3, var4, var5);
        ChestBlockEntity var6 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var6 != null) {
            var6.clearBlockCache();
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        ChestBlockEntity var7 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getSize(); var8++) {
                ItemStack var9 = var7.getItem(var8);
                if (var9 != null) {
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var9.size > 0) {
                        int var13 = this.random.nextInt(21) + 10;
                        if (var13 > var9.size) {
                            var13 = var9.size;
                        }

                        var9.size -= var13;
                        ItemEntity var14 = new ItemEntity(
                            var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.getItem(), var13, var9.getMetadata())
                        );
                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        if (var9.hasNbt()) {
                            var14.getItem().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        var1.addEntity(var14);
                    }
                }
            }

            var1.updateNeighborComparators(var2, var3, var4, var5);
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        Inventory var10 = this.getInventory(var1, var2, var3, var4);
        if (var10 != null) {
            var5.openChestMenu(var10);
        }

        return true;
    }

    public Inventory getInventory(World var1, int var2, int var3, int var4) {
        Inventory var5 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var5 == null) {
            return null;
        }

        if (var1.isSolidBlock(var2, var3 + 1, var4)) {
            return null;
        }

        if (isLockedByOcelot(var1, var2, var3, var4)) {
            return null;
        }

        if (var1.getBlock(var2 - 1, var3, var4) != this || !var1.isSolidBlock(var2 - 1, var3 + 1, var4) && !isLockedByOcelot(var1, var2 - 1, var3, var4)) {
            if (var1.getBlock(var2 + 1, var3, var4) != this || !var1.isSolidBlock(var2 + 1, var3 + 1, var4) && !isLockedByOcelot(var1, var2 + 1, var3, var4)) {
                if (var1.getBlock(var2, var3, var4 - 1) != this
                    || !var1.isSolidBlock(var2, var3 + 1, var4 - 1) && !isLockedByOcelot(var1, var2, var3, var4 - 1)) {
                    if (var1.getBlock(var2, var3, var4 + 1) != this
                        || !var1.isSolidBlock(var2, var3 + 1, var4 + 1) && !isLockedByOcelot(var1, var2, var3, var4 + 1)) {
                        if (var1.getBlock(var2 - 1, var3, var4) == this) {
                            var5 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2 - 1, var3, var4), var5);
                        }

                        if (var1.getBlock(var2 + 1, var3, var4) == this) {
                            var5 = new DoubleInventory("container.chestDouble", var5, (ChestBlockEntity)var1.getBlockEntity(var2 + 1, var3, var4));
                        }

                        if (var1.getBlock(var2, var3, var4 - 1) == this) {
                            var5 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4 - 1), var5);
                        }

                        if (var1.getBlock(var2, var3, var4 + 1) == this) {
                            var5 = new DoubleInventory("container.chestDouble", var5, (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4 + 1));
                        }

                        return var5;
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
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (!this.isSignalSource()) {
            return 0;
        }

        int var6 = ((ChestBlockEntity)var1.getBlockEntity(var2, var3, var4)).viewerCount;
        return MathHelper.clamp(var6, 0, 15);
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? this.getSignal(var1, var2, var3, var4, var5) : 0;
    }

    private static boolean isLockedByOcelot(World var0, int var1, int var2, int var3) {
        for (OcelotEntity var5 : var0.getEntitiesOfType(OcelotEntity.class, Box.getPool().create(var1, var2 + 1, var3, var1 + 1, var2 + 2, var3 + 1))) {
            OcelotEntity var6 = var5;
            if (var6.isSitting()) {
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
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return InventoryMenu.getAnalogSignal(this.getInventory(var1, var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("planks_oak");
    }
}

