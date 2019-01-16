package net.minecraft.unmapped;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_79922544 extends FurnaceBlockEntity {
    public C_79922544() {
        super(BlockEntityType.FURNACE, RecipeType.SMELTING);
    }

    @Override
    protected Text m_68140721() {
        return new TranslatableText("container.furnace");
    }

    @Override
    protected InventoryMenu m_98062691(int i, PlayerInventory playerInventory) {
        return new C_55596534(i, playerInventory, this, this.f_31105159);
    }
}

