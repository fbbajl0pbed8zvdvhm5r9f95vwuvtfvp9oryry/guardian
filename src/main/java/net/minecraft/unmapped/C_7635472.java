package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class C_7635472 extends InventoryMenu {
    private final Inventory f_3699939;
    private final C_3432227 f_2787311;

    public C_7635472(int i) {
        this(i, new SimpleInventory(1), new C_9609488(1));
    }

    public C_7635472(int i, Inventory inventory, C_3432227 c_3432227) {
        super(C_1533903.f_9995608, i);
        m_0878875(inventory, 1);
        m_3168897(c_3432227, 1);
        this.f_3699939 = inventory;
        this.f_2787311 = c_3432227;
        this.addSlot(new InventorySlot(inventory, 0, 0, 0) {
            @Override
            public void markDirty() {
                super.markDirty();
                C_7635472.this.onContentsChanged(this.inventory);
            }
        });
        this.m_0778704(c_3432227);
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        if (i >= 100) {
            int j = i - 100;
            this.setData(0, j);
            return true;
        }

        switch (i) {
            case 1:
                int l = this.f_2787311.m_9543627(0);
                this.setData(0, l - 1);
                return true;
            case 2:
                int k = this.f_2787311.m_9543627(0);
                this.setData(0, k + 1);
                return true;
            case 3:
                if (!playerEntity.canModifyWorld()) {
                    return false;
                }

                ItemStack itemStack = this.f_3699939.removeItemQuietly(0);
                this.f_3699939.markDirty();
                if (!playerEntity.inventory.addItem(itemStack)) {
                    playerEntity.dropItem(itemStack, false);
                }

                return true;
            default:
                return false;
        }
    }

    @Override
    public void setData(int i, int j) {
        super.setData(i, j);
        this.updateListeners();
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.f_3699939.isValid(playerEntity);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack m_4232713() {
        return this.f_3699939.getItem(0);
    }

    @Environment(EnvType.CLIENT)
    public int m_1958722() {
        return this.f_2787311.m_9543627(0);
    }
}

