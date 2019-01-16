package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class C_9208451 extends FurnaceMenu {
    public C_9208451(int i, PlayerInventory playerInventory) {
        super(C_1533903.f_7258191, RecipeType.SMELTING, i, playerInventory);
    }

    public C_9208451(int i, PlayerInventory playerInventory, Inventory inventory, C_3432227 c_3432227) {
        super(C_1533903.f_7258191, RecipeType.SMELTING, i, playerInventory, inventory, c_3432227);
    }

    @Override
    public void m_9409339(boolean bl, Recipe<?> recipe, ServerPlayerEntity serverPlayerEntity) {
        new C_8654054<>(this).clickRecipe(serverPlayerEntity, (Recipe<Inventory>)recipe, bl);
    }
}

