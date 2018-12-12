package net.minecraft.unmapped;

import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.crafting.recipe.BlastFurnaceRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_8710623 extends FurnaceMenu {
    public C_8710623(PlayerInventory playerInventory, Inventory inventory) {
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
    protected boolean m_5239256(ItemStack itemStack) {
        return BlastFurnaceBlockEntity.isFuel(itemStack);
    }
}

