package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;

@Environment(EnvType.CLIENT)
class class_416 extends ScreenHandler {
    public List field_1384 = Lists.newArrayList();

    public class_416(PlayerEntity var1) {
        PlayerInventory var2 = var1.inventory;

        for (int var3 = 0; var3 < 5; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.addSlot(new Slot(CreativeInventoryScreen.method_1149(), var3 * 9 + var4, 9 + var4 * 18, 18 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.addSlot(new Slot(var2, var5, 9 + var5 * 18, 112));
        }

        this.method_1152(0.0F);
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return true;
    }

    public void method_1152(float var1) {
        int var2 = (this.field_1384.size() + 9 - 1) / 9 - 5;
        int var3 = (int)(var1 * var2 + 0.5);
        if (var3 < 0) {
            var3 = 0;
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
                int var6 = var5 + (var4 + var3) * 9;
                if (var6 >= 0 && var6 < this.field_1384.size()) {
                    CreativeInventoryScreen.method_1149().setInvStack(var5 + var4 * 9, (ItemStack)this.field_1384.get(var6));
                } else {
                    CreativeInventoryScreen.method_1149().setInvStack(var5 + var4 * 9, null);
                }
            }
        }
    }

    public boolean method_1153() {
        return this.field_1384.size() > 45;
    }

    @Override
    protected void onSlotClick(int var1, int var2, boolean var3, PlayerEntity var4) {
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        if (var2 >= this.slots.size() - 9 && var2 < this.slots.size()) {
            Slot var3 = (Slot)this.slots.get(var2);
            if (var3 != null && var3.hasStack()) {
                var3.setStack(null);
            }
        }

        return null;
    }

    @Override
    public boolean canInsertIntoSlot(ItemStack var1, Slot var2) {
        return var2.y > 90;
    }

    @Override
    public boolean canInsertIntoSlot(Slot var1) {
        return var1.inventory instanceof PlayerInventory || var1.y > 90 && var1.x <= 162;
    }
}

