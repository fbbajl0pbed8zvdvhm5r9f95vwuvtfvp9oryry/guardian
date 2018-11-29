package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class C_73406004 extends InventoryMenuScreen implements InventoryMenuListener {
    private static final Identifier f_96812740 = new Identifier("textures/gui/container/grindstone.png");
    private final C_05234102 f_03412970;
    private final PlayerInventory f_66180472;

    public C_73406004(PlayerInventory playerInventory, World world) {
        super(new C_05234102(playerInventory, world));
        this.f_66180472 = playerInventory;
        this.f_03412970 = (C_05234102)this.menu;
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = I18n.translate("container.grindstone_title");
        this.textRenderer.draw(string, 8.0F, 6.0F, 4210752);
        this.textRenderer.draw(this.f_66180472.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.renderMenuBackground(f, i, j);
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_96812740);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if ((this.f_03412970.getSlot(0).hasItem() || this.f_03412970.getSlot(1).hasItem()) && !this.f_03412970.getSlot(2).hasItem()) {
            this.drawTexture(k + 92, l + 31, this.backgroundWidth, 0, 28, 21);
        }
    }

    @Override
    public void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList) {
    }

    @Override
    public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
    }

    @Override
    public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
    }

    @Override
    public void updateData(InventoryMenu inventoryMenu, Inventory inventory) {
    }
}

