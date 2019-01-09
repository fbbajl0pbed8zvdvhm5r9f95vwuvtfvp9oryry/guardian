package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.FurnaceRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_9208451 extends FurnaceMenu<C_9208451> {
    public C_9208451(int i, PlayerInventory playerInventory) {
        super(i, playerInventory);
    }

    public C_9208451(int i, PlayerInventory playerInventory, Inventory inventory, C_3432227 c_3432227) {
        super(i, playerInventory, inventory, c_3432227);
    }

    @Override
    public C_1533903<C_9208451> m_1934261() {
        return C_1533903.f_7258191;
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
    protected boolean m_5239256(ItemStack itemStack) {
        return C_8546108.isFuel(itemStack);
    }
}

