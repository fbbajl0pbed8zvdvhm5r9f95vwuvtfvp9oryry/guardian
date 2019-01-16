package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public interface Recipe<C extends Inventory> {
    boolean matches(C inventory, World world);

    ItemStack getResult(C inventory);

    @Environment(EnvType.CLIENT)
    boolean fits(int i, int j);

    ItemStack getResult();

    default DefaultedList<ItemStack> getRemainder(C inventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(inventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            Item item = inventory.getItem(i).getItem();
            if (item.hasRecipeRemainder()) {
                defaultedList.set(i, new ItemStack(item.getRecipeRemainder()));
            }
        }

        return defaultedList;
    }

    default DefaultedList<Ingredient> getIngredients() {
        return DefaultedList.ofNull();
    }

    default boolean isSpecial() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    default String getGroup() {
        return "";
    }

    @Environment(EnvType.CLIENT)
    default ItemStack getRecipeBlock() {
        return new ItemStack(Blocks.CRAFTING_TABLE);
    }

    Identifier getId();

    RecipeSerializers<?> getSerializer();

    RecipeType<?> getRecipeType();
}

