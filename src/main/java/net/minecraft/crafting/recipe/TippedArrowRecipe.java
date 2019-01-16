package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

public class TippedArrowRecipe extends CustomRecipe {
    public TippedArrowRecipe(Identifier identifier) {
        super(identifier);
    }

    public boolean matches(CraftingInventory craftingInventory, World world) {
        if (craftingInventory.m_20993384() == 3 && craftingInventory.m_67861874() == 3) {
            for (int i = 0; i < craftingInventory.m_20993384(); i++) {
                for (int j = 0; j < craftingInventory.m_67861874(); j++) {
                    ItemStack itemStack = craftingInventory.getItem(i + j * craftingInventory.m_20993384());
                    if (itemStack.isEmpty()) {
                        return false;
                    }

                    Item item = itemStack.getItem();
                    if (i == 1 && j == 1) {
                        if (item != Items.LINGERING_POTION) {
                            return false;
                        }
                    } else if (item != Items.ARROW) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = craftingInventory.getItem(1 + craftingInventory.m_20993384());
        if (itemStack.getItem() != Items.LINGERING_POTION) {
            return ItemStack.EMPTY;
        }

        ItemStack itemStack2 = new ItemStack(Items.TIPPED_ARROW, 8);
        PotionUtils.setPotion(itemStack2, PotionUtils.getPotion(itemStack));
        PotionUtils.setCustomPotionEffects(itemStack2, PotionUtils.getCustomPotionEffects(itemStack));
        return itemStack2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i >= 2 && j >= 2;
    }

    @Override
    public RecipeSerializers<?> getSerializer() {
        return RecipeSerializers.TIPPED_ARROW;
    }
}

