package net.minecraft.unmapped;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.FurnaceRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_8546108 extends FurnaceBlockEntity {
    public C_8546108() {
        super(BlockEntityType.FURNACE);
    }

    @Override
    protected Text m_2185983() {
        return new TranslatableText("container.furnace");
    }

    @Override
    protected int m_0285361() {
        FurnaceRecipe furnaceRecipe = (FurnaceRecipe)this.world.getCraftingManager().findRecipe(this, this.world);
        return furnaceRecipe != null ? furnaceRecipe.getTime() : super.m_0285361();
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this ? false : super.isValid(playerEntity);
    }

    @Override
    public String getMenuType() {
        return "minecraft:furnace";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_9208451(playerInventory, this);
    }
}

