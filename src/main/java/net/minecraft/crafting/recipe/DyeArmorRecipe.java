package net.minecraft.crafting.recipe;

import java.util.ArrayList;
import net.minecraft.block.WoolBlock;
import net.minecraft.entity.mob.passive.animal.SheepEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorItem__Tier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class DyeArmorRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory var1) {
        ItemStack var2 = null;
        ArrayList var3 = new ArrayList();

        for (int var4 = 0; var4 < var1.getSize(); var4++) {
            ItemStack var5 = var1.getItem(var4);
            if (var5 != null) {
                if (var5.getItem() instanceof ArmorItem) {
                    ArmorItem var6 = (ArmorItem)var5.getItem();
                    if (var6.getTier() != ArmorItem__Tier.CLOTH || var2 != null) {
                        return false;
                    }

                    var2 = var5;
                } else {
                    if (var5.id != Item.DYE.id) {
                        return false;
                    }

                    var3.add(var5);
                }
            }
        }

        return var2 != null && !var3.isEmpty();
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = null;
        int[] var3 = new int[3];
        int var4 = 0;
        ArmorItem var5 = null;

        for (int var6 = 0; var6 < var1.getSize(); var6++) {
            ItemStack var7 = var1.getItem(var6);
            if (var7 != null) {
                if (var7.getItem() instanceof ArmorItem) {
                    var5 = (ArmorItem)var7.getItem();
                    if (var5.getTier() != ArmorItem__Tier.CLOTH || var2 != null) {
                        return null;
                    }

                    var2 = var7.copy();
                    if (var5.hasColor(var7)) {
                        int var8 = var5.getColor(var2);
                        float var9 = (var8 >> 16 & 0xFF) / 255.0F;
                        float var10 = (var8 >> 8 & 0xFF) / 255.0F;
                        float var11 = (var8 & 0xFF) / 255.0F;
                        var3[0] = (int)(var3[0] + var9 * 255.0F);
                        var3[1] = (int)(var3[1] + var10 * 255.0F);
                        var3[2] = (int)(var3[2] + var11 * 255.0F);
                        var4++;
                    }
                } else {
                    if (var7.id != Item.DYE.id) {
                        return null;
                    }

                    float[] var14 = SheepEntity.DYE_COLORS[WoolBlock.getBlockMetadataForItemMetadata(var7.getMetadata())];
                    int var16 = (int)(var14[0] * 255.0F);
                    int var20 = (int)(var14[1] * 255.0F);
                    int var21 = (int)(var14[2] * 255.0F);
                    var3[0] += var16;
                    var3[1] += var20;
                    var3[2] += var21;
                    var4++;
                }
            }
        }

        if (var5 == null) {
            return null;
        }

        int var12 = var3[0] / var4;
        int var13 = var3[1] / var4;
        int var15 = var3[2] / var4;
        int var17 = var12;
        var17 = (var17 << 8) + var13;
        var17 = (var17 << 8) + var15;
        var5.setColor(var2, var17);
        return var2;
    }

    @Override
    public int size() {
        return 10;
    }

    @Override
    public ItemStack getResult() {
        return null;
    }
}

