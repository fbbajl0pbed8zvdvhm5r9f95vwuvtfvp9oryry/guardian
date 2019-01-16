package net.minecraft.unmapped;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_8546108 extends FurnaceBlockEntity {
    public C_8546108() {
        super(BlockEntityType.FURNACE, RecipeType.SMELTING);
    }

    @Override
    protected Text m_2185983() {
        return new TranslatableText("container.furnace");
    }

    @Override
    protected InventoryMenu m_8820840(int i, PlayerInventory playerInventory) {
        return new C_9208451(i, playerInventory, this, this.f_0458208);
    }
}

