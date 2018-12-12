package net.minecraft.unmapped;

import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.crafting.recipe.BlastFurnaceRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_15220194 extends FurnaceMenu {
    public C_15220194(PlayerInventory playerInventory, Inventory inventory) {
        super(playerInventory, inventory);
    }

    @Override
    protected boolean isSmeltable(ItemStack itemStack) {
        for (Recipe recipe : this.world.getCraftingManager().getRecipes()) {
            if (recipe instanceof BlastFurnaceRecipe && recipe.getIngredients().get(0).test(itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean m_50080364(ItemStack itemStack) {
        return BlastFurnaceBlockEntity.isFuel(itemStack);
    }
}

