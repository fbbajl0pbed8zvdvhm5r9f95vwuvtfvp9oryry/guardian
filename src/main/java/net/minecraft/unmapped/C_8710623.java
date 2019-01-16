package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;

public class C_8710623 extends FurnaceMenu {
    public C_8710623(int i, PlayerInventory playerInventory) {
        super(C_1533903.f_5900494, RecipeType.BLASTING, i, playerInventory);
    }

    public C_8710623(int i, PlayerInventory playerInventory, Inventory inventory, C_3432227 c_3432227) {
        super(C_1533903.f_5900494, RecipeType.BLASTING, i, playerInventory, inventory, c_3432227);
    }
}

