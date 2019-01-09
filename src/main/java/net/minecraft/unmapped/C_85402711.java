package net.minecraft.unmapped;

import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.SmokerRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;

public class C_85402711 extends FurnaceMenu<C_85402711> {
    public C_85402711(int i, PlayerInventory playerInventory) {
        super(i, playerInventory);
    }

    public C_85402711(int i, PlayerInventory playerInventory, Inventory inventory, C_45135695 c_45135695) {
        super(i, playerInventory, inventory, c_45135695);
    }

    @Override
    public C_43668050<C_85402711> m_20734866() {
        return C_43668050.f_80069621;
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

