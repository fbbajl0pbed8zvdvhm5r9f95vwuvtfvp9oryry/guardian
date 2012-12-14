package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class JukeboxBlock extends BlockWithEntity {
    protected JukeboxBlock(int var1, int var2) {
        super(var1, var2, Material.WOOD);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public int method_395(int var1) {
        return this.field_439 + (var1 == 1 ? 1 : 0);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.getBlockData(var2, var3, var4) == 0) {
            return false;
        }

        this.method_370(var1, var2, var3, var4);
        return true;
    }

    public void method_369(World var1, int var2, int var3, int var4, ItemStack var5) {
        if (!var1.isClient) {
            JukeboxBlockEntity var6 = (JukeboxBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var6 != null) {
                var6.field_5001 = var5.copy();
                var6.markDirty();
                var1.method_3672(var2, var3, var4, 1);
            }
        }
    }

    public void method_370(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            JukeboxBlockEntity var5 = (JukeboxBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var5 != null) {
                ItemStack var6 = var5.field_5001;
                if (var6 != null) {
                    var1.dispatchEvent(1005, var2, var3, var4, 0);
                    var1.playRecord(null, var2, var3, var4);
                    var5.field_5001 = null;
                    var5.markDirty();
                    var1.method_3672(var2, var3, var4, 0);
                    float var7 = 0.7F;
                    double var8 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    double var10 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.2 + 0.6;
                    double var12 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    ItemStack var14 = var6.copy();
                    ItemEntity var15 = new ItemEntity(var1, var2 + var8, var3 + var10, var4 + var12, var14);
                    var15.pickupDelay = 10;
                    var1.spawnEntity(var15);
                }
            }
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        this.method_370(var1, var2, var3, var4);
        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isClient) {
            super.method_410(var1, var2, var3, var4, var5, var6, 0);
        }
    }

    @Override
    public BlockEntity method_309(World var1) {
        return new JukeboxBlockEntity();
    }
}

