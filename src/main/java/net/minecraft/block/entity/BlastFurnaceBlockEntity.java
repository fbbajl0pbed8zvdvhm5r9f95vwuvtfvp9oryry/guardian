package net.minecraft.block.entity;

import net.minecraft.crafting.recipe.BlastFurnaceRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_8710623;

public class BlastFurnaceBlockEntity extends FurnaceBlockEntity {
    public BlastFurnaceBlockEntity() {
        super(BlockEntityType.BLAST_FURNACE);
    }

    @Override
    protected Text m_2185983() {
        return new TranslatableText("container.blast_furnace");
    }

    @Override
    protected int m_0285361() {
        BlastFurnaceRecipe blastFurnaceRecipe = (BlastFurnaceRecipe)this.world.getCraftingManager().findRecipe(this, this.world);
        return blastFurnaceRecipe != null ? blastFurnaceRecipe.getTime() : super.m_0285361();
    }

    @Override
    protected int getFuelTime(ItemStack itemStack) {
        return super.getFuelTime(itemStack) / 2;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this ? false : super.isValid(playerEntity);
    }

    @Override
    public String getMenuType() {
        return "minecraft:blast_furnace";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_8710623(playerInventory, this);
    }
}

