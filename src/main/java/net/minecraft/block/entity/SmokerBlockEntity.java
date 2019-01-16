package net.minecraft.block.entity;

import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_85402711;

public class SmokerBlockEntity extends FurnaceBlockEntity {
    public SmokerBlockEntity() {
        super(BlockEntityType.SMOKER, RecipeType.SMOKING);
    }

    @Override
    protected Text m_68140721() {
        return new TranslatableText("container.smoker");
    }

    @Override
    protected int getFuelTime(ItemStack itemStack) {
        return super.getFuelTime(itemStack) / 2;
    }

    @Override
    protected InventoryMenu m_98062691(int i, PlayerInventory playerInventory) {
        return new C_85402711(i, playerInventory, this, this.f_31105159);
    }
}

