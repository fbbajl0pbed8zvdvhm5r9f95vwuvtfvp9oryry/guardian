package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

public class FireworksStarFadeRecipe extends CustomRecipe {
    private static final Ingredient FIREWORKS_CHARGE = Ingredient.of(Items.FIREWORKS_CHARGE);

    public FireworksStarFadeRecipe(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!(inventory instanceof CraftingInventory)) {
            return false;
        }

        boolean bl = false;
        boolean bl2 = false;

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (!itemStack.isEmpty()) {
                if (itemStack.getItem() instanceof DyeItem) {
                    bl = true;
                } else {
                    if (!FIREWORKS_CHARGE.test(itemStack)) {
                        return false;
                    }

                    if (bl2) {
                        return false;
                    }

                    bl2 = true;
                }
            }
        }

        return bl2 && bl;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        List<Integer> list = Lists.newArrayList();
        ItemStack itemStack = null;

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            Item item = itemStack2.getItem();
            if (item instanceof DyeItem) {
                list.add(((DyeItem)item).getColor().getFireworkColor());
            } else if (FIREWORKS_CHARGE.test(itemStack2)) {
                itemStack = itemStack2.copy();
                itemStack.setSize(1);
            }
        }

        if (itemStack != null && !list.isEmpty()) {
            itemStack.getOrCreateNbt("Explosion").putIntArray("FadeColors", list);
            return itemStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.FIREWORKS_STAR_FADE;
    }
}

