package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class C_55596534 extends FurnaceMenu {
    public C_55596534(int i, PlayerInventory playerInventory) {
        super(C_43668050.f_06019961, RecipeType.SMELTING, i, playerInventory);
    }

    public C_55596534(int i, PlayerInventory playerInventory, Inventory inventory, C_45135695 c_45135695) {
        super(C_43668050.f_06019961, RecipeType.SMELTING, i, playerInventory, inventory, c_45135695);
    }

    @Override
    public void m_69974222(boolean bl, Recipe<?> recipe, ServerPlayerEntity serverPlayerEntity) {
        new C_05353703<>(this).clickRecipe(serverPlayerEntity, (Recipe<Inventory>)recipe, bl);
    }
}

