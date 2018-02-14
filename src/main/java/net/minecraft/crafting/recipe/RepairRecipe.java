package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

public class RepairRecipe extends CustomRecipe {
    public RepairRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        List<ItemStack> list = Lists.newArrayList();

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                list.add(itemStack);
                if (list.size() > 1) {
                    ItemStack itemStack2 = list.get(0);
                    if (itemStack.getItem() != itemStack2.getItem()
                        || itemStack2.getSize() != 1
                        || itemStack.getSize() != 1
                        || !itemStack2.getItem().isDamageable()) {
                        return false;
                    }
                }
            }
        }

        return list.size() == 2;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        List<ItemStack> list = Lists.newArrayList();

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                list.add(itemStack);
                if (list.size() > 1) {
                    ItemStack itemStack2 = list.get(0);
                    if (itemStack.getItem() != itemStack2.getItem()
                        || itemStack2.getSize() != 1
                        || itemStack.getSize() != 1
                        || !itemStack2.getItem().isDamageable()) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (list.size() == 2) {
            ItemStack itemStack3 = list.get(0);
            ItemStack itemStack4 = list.get(1);
            if (itemStack3.getItem() == itemStack4.getItem() && itemStack3.getSize() == 1 && itemStack4.getSize() == 1 && itemStack3.getItem().isDamageable()) {
                Item item = itemStack3.getItem();
                int j = item.getMaxDamage() - itemStack3.getDamage();
                int k = item.getMaxDamage() - itemStack4.getDamage();
                int l = j + k + item.getMaxDamage() * 5 / 100;
                int m = item.getMaxDamage() - l;
                if (m < 0) {
                    m = 0;
                }

                ItemStack itemStack5 = new ItemStack(itemStack3.getItem());
                itemStack5.setDamage(m);
                return itemStack5;
            }
        }

        return ItemStack.EMPTY;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.REPAIR;
    }
}

