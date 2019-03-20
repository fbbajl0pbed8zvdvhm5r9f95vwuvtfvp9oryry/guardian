package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.inventory.CraftingInventory;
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

    public boolean matches(CraftingInventory craftingInventory, World world) {
        DyeColor dyeColor = null;
        ItemStack itemStack = null;
        ItemStack itemStack2 = null;

        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack3 = craftingInventory.getItem(i);
            Item item = itemStack3.getItem();
            if (item instanceof BannerItem) {
                BannerItem bannerItem = (BannerItem)item;
                if (dyeColor == null) {
                    dyeColor = bannerItem.getBaseColor();
                } else if (dyeColor != bannerItem.getBaseColor()) {
                    return false;
                }

                int j = BannerBlockEntity.getPatternCount(itemStack3);
                if (j > 6) {
                    return false;
                }

                if (j > 0) {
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

    public ItemStack getResult(CraftingInventory craftingInventory) {
        for (int i = 0; i < craftingInventory.getSize(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (!itemStack.isEmpty()) {
                int j = BannerBlockEntity.getPatternCount(itemStack);
                if (j > 0 && j <= 6) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    return itemStack2;
                }
            }
        }

        return ItemStack.EMPTY;
    }

    public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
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
    public RecipeSerializers<?> getSerializer() {
        return RecipeSerializers.BANNER_DUPLICATE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= 2;
    }
}

