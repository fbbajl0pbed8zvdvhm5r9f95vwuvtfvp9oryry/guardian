package net.minecraft.unmapped;

import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.crafting.recipe.BlastFurnaceRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_8710623 extends FurnaceMenu<C_8710623> {
    public C_8710623(int i, PlayerInventory playerInventory) {
        super(i, playerInventory);
    }

    public C_8710623(int i, PlayerInventory playerInventory, Inventory inventory, C_3432227 c_3432227) {
        super(i, playerInventory, inventory, c_3432227);
    }

    @Override
    public C_1533903<C_8710623> m_1934261() {
        return C_1533903.f_5900494;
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

