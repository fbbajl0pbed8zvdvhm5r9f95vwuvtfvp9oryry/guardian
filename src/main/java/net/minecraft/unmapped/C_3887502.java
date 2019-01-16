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
public class C_3887502 extends C_0729582 implements C_0984390<C_7635472> {
    private final C_7635472 f_5241769;
    private final InventoryMenuListener f_2716087 = new InventoryMenuListener() {
        @Override
        public void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList) {
            C_3887502.this.m_2002853();
        }

        @Override
        public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
            C_3887502.this.m_2002853();
        }

        @Override
        public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
            if (i == 0) {
                C_3887502.this.m_3711043();
            }
        }
    };

    public C_3887502(C_7635472 c_7635472, PlayerInventory playerInventory, Text text) {
        this.f_5241769 = c_7635472;
    }

    public C_7635472 m_6059588() {
        return this.f_5241769;
    }

    @Override
    protected void init() {
        super.init();
        this.f_5241769.addListener(this.f_2716087);
    }

    @Override
    public void close() {
        this.minecraft.player.closeMenu();
        super.close();
    }

    @Override
    public void removed() {
        super.removed();
        this.f_5241769.removeListener(this.f_2716087);
    }

    @Override
    protected void m_9521805() {
        if (this.minecraft.player.canModifyWorld()) {
            this.addButton(new ButtonWidget(0, this.width / 2 - 100, 196, 98, 20, I18n.translate("gui.done")) {
                @Override
                public void click(double d, double e) {
                    C_3887502.this.minecraft.openScreen(null);
                }
            });
            this.addButton(new ButtonWidget(3, this.width / 2 + 2, 196, 98, 20, I18n.translate("lectern.take_book")) {
                @Override
                public void click(double d, double e) {
                    C_3887502.this.m_6529492(3);
                }
            });
        } else {
            super.m_9521805();
        }
    }

    @Override
    protected void m_5068666() {
        this.m_6529492(1);
    }

    @Override
    protected void m_6756277() {
        this.m_6529492(2);
    }

    @Override
    protected boolean m_7651182(int i) {
        if (i != this.f_5241769.m_1958722()) {
            this.m_6529492(100 + i);
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void m_2467892() {
    }

    private void m_6529492(int i) {
        this.minecraft.interactionManager.clickMenuButton(this.f_5241769.networkId, i);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private void m_2002853() {
        ItemStack itemStack = this.f_5241769.m_4232713();
        this.m_0129542(C_0729582.C_6940260.m_4168331(itemStack));
    }

    private void m_3711043() {
        this.m_4686138(this.f_5241769.m_1958722());
    }
}

