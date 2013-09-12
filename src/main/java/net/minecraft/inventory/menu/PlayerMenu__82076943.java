package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

class PlayerMenu__82076943 extends InventorySlot {
    PlayerMenu__82076943(PlayerMenu var1, Inventory var2, int var3, int var4, int var5, int var6) {
        super(var2, var3, var4, var5);
        this.parent = var1;
        this.parentCurrentInt = var6;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        if (var1 == null) {
            return false;
        } else if (var1.getItem() instanceof ArmorItem) {
            return ((ArmorItem)var1.getItem()).slot == this.parentCurrentInt;
        } else {
            return var1.getItem() != Item.byBlock(Blocks.PUMPKIN) && var1.getItem() != Items.SKULL ? false : this.parentCurrentInt == 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getTexture() {
        return ArmorItem.getTexture(this.parentCurrentInt);
    }
}

