package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;

public class C_9208451 extends FurnaceMenu {
    public C_9208451(int i, PlayerInventory playerInventory) {
        super(C_1533903.f_7258191, RecipeType.SMELTING, i, playerInventory);
    }

    public C_9208451(int i, PlayerInventory playerInventory, Inventory inventory, C_3432227 c_3432227) {
        super(C_1533903.f_7258191, RecipeType.SMELTING, i, playerInventory, inventory, c_3432227);
    }
}

