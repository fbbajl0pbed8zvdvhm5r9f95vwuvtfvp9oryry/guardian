package net.minecraft.unmapped;

import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.SmokerRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_85402711 extends FurnaceMenu {
    public C_85402711(PlayerInventory playerInventory, Inventory inventory) {
        super(playerInventory, inventory);
    }

    @Override
    protected boolean isSmeltable(ItemStack itemStack) {
        for (Recipe recipe : this.world.getCraftingManager().getRecipes()) {
            if (recipe instanceof SmokerRecipe && recipe.getIngredients().get(0).test(itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean m_50080364(ItemStack itemStack) {
        return SmokerBlockEntity.isFuel(itemStack);
    }
}

