package net.minecraft.unmapped;

import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.crafting.recipe.BlastFurnaceRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_15220194 extends FurnaceMenu<C_15220194> {
    public C_15220194(int i, PlayerInventory playerInventory) {
        super(i, playerInventory);
    }

    public C_15220194(int i, PlayerInventory playerInventory, Inventory inventory, C_45135695 c_45135695) {
        super(i, playerInventory, inventory, c_45135695);
    }

    @Override
    public C_43668050<C_15220194> m_20734866() {
        return C_43668050.f_87887084;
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

