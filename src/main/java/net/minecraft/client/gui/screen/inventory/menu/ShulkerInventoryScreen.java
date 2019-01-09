package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ShulkerBoxMenu;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ShulkerInventoryScreen extends InventoryMenuScreen<ShulkerBoxMenu> {
    private static final Identifier SHULKER_GUI_LOCATION = new Identifier("textures/gui/container/shulker_box.png");

    public ShulkerInventoryScreen(ShulkerBoxMenu shulkerBoxMenu, PlayerInventory playerInventory, Text text) {
        super(shulkerBoxMenu, playerInventory, text);
        this.backgroundHeight++;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.f_5314249.getFormattedString(), 8.0F, 6.0F, 4210752);
        this.textRenderer.draw(this.f_0748300.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(SHULKER_GUI_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

