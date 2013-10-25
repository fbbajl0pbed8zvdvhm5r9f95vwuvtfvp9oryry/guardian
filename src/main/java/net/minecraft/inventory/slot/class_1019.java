package net.minecraft.inventory.slot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Texture;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;

class class_1019 extends Slot {
    class_1019(PlayerScreenHandler var1, Inventory var2, int var3, int var4, int var5, int var6) {
        super(var2, var3, var4, var5);
        this.field_4132 = var1;
        this.field_4131 = var6;
    }

    @Override
    public int getMaxStackAmount() {
        return 1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        if (var1 == null) {
            return false;
        } else if (var1.getItem() instanceof ArmorItem) {
            return ((ArmorItem)var1.getItem()).slot == this.field_4131;
        } else {
            return var1.getItem() != Item.fromBlock(Blocks.PUMPKIN) && var1.getItem() != Items.SKULL ? false : this.field_4131 == 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_3297() {
        return ArmorItem.method_5457(this.field_4131);
    }
}

