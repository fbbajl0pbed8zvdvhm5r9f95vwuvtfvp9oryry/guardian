package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class HopperBlock extends BlockWithBlockEntity {
    private final Random random = new Random();

    public HopperBlock(int var1) {
        super(var1, 236, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        float var8 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var8, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var8);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(1.0F - var8, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 1.0F - var8, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = Directions.OPPOSITE[var5];
        if (var10 == 1) {
            var10 = 0;
        }

        return var10;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new HopperBlockEntity();
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        HopperBlockEntity var10 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openHopperMenu(var10);
        }

        return true;
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        HopperBlockEntity var7 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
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
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getMetadata()));
                        if (var9.hasNbt()) {
                            var14.getItem().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        var1.addEntity(var14);
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5 instanceof ItemEntity) {
            ItemEntity var6 = (ItemEntity)var5;
            ItemStack var7 = var6.getItem();
            HopperBlockEntity var8 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
            ItemStack var9 = var8.pushItem(var8, var7.copy());
            if (var9 == null) {
                var5.remove();
            } else if (var7.size != var9.size) {
                var6.setItem(var7);
            }
        }
    }

    @Override
    public int getRenderType() {
        return 38;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var1 == 1) {
            return 138;
        } else {
            return var1 == 0 ? 139 : 154;
        }
    }

    public static int getFacing(int var0) {
        return var0 & 7;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2, var3, var4));
    }
}

