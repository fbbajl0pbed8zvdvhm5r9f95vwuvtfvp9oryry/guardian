package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class C_78554740 extends InventoryMenu {
    private final Inventory f_35817288;
    private final C_45135695 f_44383068;

    public C_78554740(int i) {
        this(i, new SimpleInventory(1), new C_14823103(1));
    }

    public C_78554740(int i, Inventory inventory, C_45135695 c_45135695) {
        super(C_43668050.f_08944034, i);
        m_81676992(inventory, 1);
        m_82975971(c_45135695, 1);
        this.f_35817288 = inventory;
        this.f_44383068 = c_45135695;
        this.addSlot(new InventorySlot(inventory, 0, 0, 0) {
            @Override
            public void markDirty() {
                super.markDirty();
                C_78554740.this.onContentsChanged(this.inventory);
            }
        });
        this.m_73887176(c_45135695);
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
                int l = this.f_44383068.m_23397347(0);
                this.setData(0, l - 1);
                return true;
            case 2:
                int k = this.f_44383068.m_23397347(0);
                this.setData(0, k + 1);
                return true;
            case 3:
                if (!playerEntity.canModifyWorld()) {
                    return false;
                }

                ItemStack itemStack = this.f_35817288.removeItemQuietly(0);
                this.f_35817288.markDirty();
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
        return this.f_35817288.isValid(playerEntity);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack m_23580901() {
        return this.f_35817288.getItem(0);
    }

    @Environment(EnvType.CLIENT)
    public int m_39430785() {
        return this.f_44383068.m_23397347(0);
    }
}

