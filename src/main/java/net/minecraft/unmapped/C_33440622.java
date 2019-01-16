package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.DefaultedList;

@Environment(EnvType.CLIENT)
public class C_33440622 extends C_41700772 implements C_20060509<C_78554740> {
    private final C_78554740 f_18738302;
    private final InventoryMenuListener f_73189531 = new InventoryMenuListener() {
        @Override
        public void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList) {
            C_33440622.this.m_90449987();
        }

        @Override
        public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
            C_33440622.this.m_90449987();
        }

        @Override
        public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
            if (i == 0) {
                C_33440622.this.m_90313089();
            }
        }
    };

    public C_33440622(C_78554740 c_78554740, PlayerInventory playerInventory, Text text) {
        this.f_18738302 = c_78554740;
    }

    public C_78554740 m_68024730() {
        return this.f_18738302;
    }

    @Override
    protected void init() {
        super.init();
        this.f_18738302.addListener(this.f_73189531);
    }

    @Override
    public void close() {
        this.minecraft.player.closeMenu();
        super.close();
    }

    @Override
    public void removed() {
        super.removed();
        this.f_18738302.removeListener(this.f_73189531);
    }

    @Override
    protected void m_84877155() {
        if (this.minecraft.player.canModifyWorld()) {
            this.addButton(new ButtonWidget(0, this.width / 2 - 100, 196, 98, 20, I18n.translate("gui.done")) {
                @Override
                public void click(double d, double e) {
                    C_33440622.this.minecraft.openScreen(null);
                }
            });
            this.addButton(new ButtonWidget(3, this.width / 2 + 2, 196, 98, 20, I18n.translate("lectern.take_book")) {
                @Override
                public void click(double d, double e) {
                    C_33440622.this.m_57305111(3);
                }
            });
        } else {
            super.m_84877155();
        }
    }

    @Override
    protected void m_35072391() {
        this.m_57305111(1);
    }

    @Override
    protected void m_52182346() {
        this.m_57305111(2);
    }

    @Override
    protected boolean m_70739960(int i) {
        if (i != this.f_18738302.m_39430785()) {
            this.m_57305111(100 + i);
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void m_30496038() {
    }

    private void m_57305111(int i) {
        this.minecraft.interactionManager.clickMenuButton(this.f_18738302.networkId, i);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private void m_90449987() {
        ItemStack itemStack = this.f_18738302.m_23580901();
        this.m_62110403(C_41700772.C_45919617.m_37701800(itemStack));
    }

    private void m_90313089() {
        this.m_81929277(this.f_18738302.m_39430785());
    }
}

