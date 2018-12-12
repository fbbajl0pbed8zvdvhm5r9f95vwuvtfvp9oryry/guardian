package net.minecraft.unmapped;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.FurnaceRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_79922544 extends FurnaceBlockEntity {
    public C_79922544() {
        super(BlockEntityType.FURNACE);
    }

    @Override
    protected Text m_68140721() {
        return new TranslatableText("container.furnace");
    }

    @Override
    protected int m_50025340() {
        FurnaceRecipe furnaceRecipe = (FurnaceRecipe)this.world.getCraftingManager().findRecipe(this, this.world);
        return furnaceRecipe != null ? furnaceRecipe.getTime() : super.m_50025340();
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
        return new C_55596534(playerInventory, this);
    }
}

