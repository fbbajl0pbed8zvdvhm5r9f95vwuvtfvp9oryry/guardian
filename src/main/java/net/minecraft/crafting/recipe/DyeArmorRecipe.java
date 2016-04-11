package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class DyeArmorRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        ItemStack itemStack = null;
        List<ItemStack> list = Lists.newArrayList();

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack2 = craftingInventory.getItem(i);
            if (itemStack2 != null) {
                if (itemStack2.getItem() instanceof ArmorItem) {
                    ArmorItem armorItem = (ArmorItem)itemStack2.getItem();
                    if (armorItem.getTier() != ArmorItem.Tier.CLOTH || itemStack != null) {
                        return false;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.DYE) {
                        return false;
                    }

                    list.add(itemStack2);
                }
            }
        }

        return itemStack != null && !list.isEmpty();
    }

    @Nullable
    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = null;
        int[] is = new int[3];
        int i = 0;
        int j = 0;
        ArmorItem armorItem = null;

        for (int k = 0; k < craftingInventory.getSize(); k++) {
            ItemStack itemStack2 = craftingInventory.getItem(k);
            if (itemStack2 != null) {
                if (itemStack2.getItem() instanceof ArmorItem) {
                    armorItem = (ArmorItem)itemStack2.getItem();
                    if (armorItem.getTier() != ArmorItem.Tier.CLOTH || itemStack != null) {
                        return null;
                    }

                    itemStack = itemStack2.copy();
                    itemStack.size = 1;
                    if (armorItem.hasColor(itemStack2)) {
                        int l = armorItem.getColor(itemStack);
                        float f = (l >> 16 & 0xFF) / 255.0F;
                        float g = (l >> 8 & 0xFF) / 255.0F;
                        float h = (l & 0xFF) / 255.0F;
                        i = (int)(i + Math.max(f, Math.max(g, h)) * 255.0F);
                        is[0] = (int)(is[0] + f * 255.0F);
                        is[1] = (int)(is[1] + g * 255.0F);
                        is[2] = (int)(is[2] + h * 255.0F);
                        j++;
                    }
                } else {
                    if (itemStack2.getItem() != Items.DYE) {
                        return null;
                    }

                    float[] fs = SheepEntity.getColorRgb(DyeColor.byMetadata(itemStack2.getMetadata()));
                    int m = (int)(fs[0] * 255.0F);
                    int n = (int)(fs[1] * 255.0F);
                    int o = (int)(fs[2] * 255.0F);
                    i += Math.max(m, Math.max(n, o));
                    is[0] += m;
                    is[1] += n;
                    is[2] += o;
                    j++;
                }
            }
        }

        if (armorItem == null) {
            return null;
        }

        int p = is[0] / j;
        int q = is[1] / j;
        int r = is[2] / j;
        float s = (float)i / j;
        float t = Math.max(p, Math.max(q, r));
        p = (int)(p * s / t);
        q = (int)(q * s / t);
        r = (int)(r * s / t);
        int u = p;
        u = (u << 8) + q;
        u = (u << 8) + r;
        armorItem.setColor(itemStack, u);
        return itemStack;
    }

    @Override
    public int size() {
        return 10;
    }

    @Nullable
    @Override
    public ItemStack getResult() {
        return null;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
        ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

        for (int i = 0; i < itemStacks.length; i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack != null && itemStack.getItem().hasRecipeRemainder()) {
                itemStacks[i] = new ItemStack(itemStack.getItem().getRecipeRemainder());
            }
        }

        return itemStacks;
    }
}

