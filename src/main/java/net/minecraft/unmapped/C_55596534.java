package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.FurnaceRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_55596534 extends FurnaceMenu<C_55596534> {
    public C_55596534(int i, PlayerInventory playerInventory) {
        super(i, playerInventory);
    }

    public C_55596534(int i, PlayerInventory playerInventory, Inventory inventory, C_45135695 c_45135695) {
        super(i, playerInventory, inventory, c_45135695);
    }

    @Override
    public C_43668050<C_55596534> m_20734866() {
        return C_43668050.f_06019961;
    }

    @Override
    protected boolean isSmeltable(ItemStack itemStack) {
        for (Recipe recipe : this.world.getCraftingManager().getRecipes()) {
            if (recipe instanceof FurnaceRecipe && recipe.getIngredients().get(0).test(itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean m_50080364(ItemStack itemStack) {
        return C_79922544.isFuel(itemStack);
    }
}

