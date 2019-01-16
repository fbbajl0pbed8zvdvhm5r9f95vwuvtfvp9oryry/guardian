package net.minecraft.unmapped;

import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;

public class C_85402711 extends FurnaceMenu {
    public C_85402711(int i, PlayerInventory playerInventory) {
        super(C_43668050.f_80069621, RecipeType.SMOKING, i, playerInventory);
    }

    public C_85402711(int i, PlayerInventory playerInventory, Inventory inventory, C_45135695 c_45135695) {
        super(C_43668050.f_80069621, RecipeType.SMOKING, i, playerInventory, inventory, c_45135695);
    }
}

