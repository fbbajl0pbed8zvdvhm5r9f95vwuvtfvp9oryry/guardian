package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BannerItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class BannerDuplicateRecipe extends CustomRecipe {
    public BannerDuplicateRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        DyeColor dyeColor = null;
        ItemStack itemStack = null;
        ItemStack itemStack2 = null;

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack3 = inventory.getItem(i);
            Item item = itemStack3.getItem();
            if (item instanceof BannerItem) {
                BannerItem bannerItem = (BannerItem)item;
                if (dyeColor == null) {
                    dyeColor = bannerItem.getBaseColor();
                } else if (dyeColor != bannerItem.getBaseColor()) {
                    return false;
                }

                boolean bl = BannerBlockEntity.getPatternCount(itemStack3) > 0;
                if (bl) {
                    if (itemStack != null) {
                        return false;
                    }

                    itemStack = itemStack3;
                } else {
                    if (itemStack2 != null) {
                        return false;
                    }

                    itemStack2 = itemStack3;
                }
            }
        }

        return itemStack != null && itemStack2 != null;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty() && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setSize(1);
                return itemStack2;
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(Inventory inventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(inventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                if (itemStack.getItem().hasRecipeRemainder()) {
                    defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
                } else if (itemStack.hasNbt() && BannerBlockEntity.getPatternCount(itemStack) > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    defaultedList.set(i, itemStack2);
                }
            }
        }

        return defaultedList;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.BANNER_DUPLICATE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= 2;
    }
}

